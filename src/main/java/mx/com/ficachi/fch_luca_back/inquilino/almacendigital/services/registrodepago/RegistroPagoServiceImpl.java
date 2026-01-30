package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.GuardadoRegistroPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.LocalTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;


@Service
public class RegistroPagoServiceImpl implements RegistroPagoService {

    private final RegistroPagoRepository registroPagoRepository;
    private final CacheTemporalRedis cacheTemporalRedis;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    Logger logger = Logger.getLogger(RegistroPagoServiceImpl.class.getName());

    @Autowired
    public RegistroPagoServiceImpl(RegistroPagoRepository registroPagoRepository,
                                   CacheTemporalRedis cacheTemporalRedis,
                                   RedisTemplate redisTemplate,
                                   ObjectMapper objectMapper) {
        this.registroPagoRepository = registroPagoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Metodo que se encarga de devolver la lista de facturas
     * @param filtros que se aplicaran a la consulta SQL
     * @param request para cuestion de servicio
     * @return Lista de facturas y sus hijos
     * @throws JsonProcessingException s
     */
    @Override
    public List<Map<String, Object>> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {
        });

        int page = filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;
        int size = 50;

        String ejercicio = (String) filtrosMap.get("ejercicio");
        String periodo = (String) filtrosMap.get("periodo");
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String metodo = (String) filtrosMap.get("metodo");
        String forma = (String) filtrosMap.get("forma");

        Pageable pageable = PageRequest.of(page, size);
        List<LocalDateTime> fechas = buscarPorMes(ejercicio, periodo);
        LocalDateTime fechaInicio = fechas.get(0);
        LocalDateTime fechaFin = fechas.get(1);



        long totalPadres = registroPagoRepository.contarTotalPadres(uso, metodo, forma, emisor, fechaInicio, fechaFin);
        int ultimaPaginaDePadres = (totalPadres == 0) ? 0 : (int) ((totalPadres - 1) / size);
        if (page > ultimaPaginaDePadres) {
            return new ArrayList<>();
        }
        System.out.println("PAGINA: " + ultimaPaginaDePadres);

        List<Map<String, Object>> listaOriginal = registroPagoRepository.obtenerListaXML(
                uso, metodo, forma, emisor, fechaInicio, fechaFin, pageable
        );

        if (listaOriginal.isEmpty() && page > 0) {  // todo mandar huerfanos
            return new ArrayList<>();
        }

        List<Map<String, Object>> listaXml = hacerModificable(listaOriginal);

        List<String> listaUuidsPadres = listaXml.stream()
                .map(p -> (String) p.get("UUID"))
                .filter(Objects::nonNull)
                .toList();

        List<Map<String, Object>> listaHijos = new ArrayList<>();

        if (!listaUuidsPadres.isEmpty()) {
            listaHijos = registroPagoRepository.obtenerHijosXML(listaUuidsPadres, forma, emisor);
        }

        List<Map<String, Object>> listaHijosAbonos = registroPagoRepository.obtenerAbonos(
                listaUuidsPadres, forma, emisor
        );

        List<Map<String, Object>> listaTodosLosHijos = new ArrayList<>();
        listaTodosLosHijos.addAll(listaHijos);
        listaTodosLosHijos.addAll(listaHijosAbonos);

        List<Map<String, Object>> listaFinal = new ArrayList<>(unirPadresEHijos(listaXml, listaTodosLosHijos));



        if (page == ultimaPaginaDePadres) {
            List<Map<String, Object>> listaHuerfanos = registroPagoRepository.obtenerHuerfanos(forma, emisor, fechaInicio, fechaFin);

            if (!listaHuerfanos.isEmpty()) {
                List<Map<String, Object>> huerfanosProcesados = prepararHuerfanos(listaHuerfanos);
                listaFinal.addAll(huerfanosProcesados);
            }
        }

         guardarPagos(listaFinal);

        return listaFinal;
    }

    /**
     * Metodo que devuelve el periodo de un periodo especificado
     * @param anio ejerciio
     * @param mes periodo
     * @return map de Tiempos
     */
    public List<LocalDateTime> buscarPorMes(String anio, String mes) {
        int year = anio != null ? Integer.parseInt(anio) : 0;
        int month = mes != null ? Integer.parseInt(mes) : 0;

        YearMonth anioMes = YearMonth.of(year, month);
        LocalDateTime fechaInicio = anioMes.atDay(1).atStartOfDay();
        LocalDateTime fechaFin = anioMes.atEndOfMonth().atTime(LocalTime.MAX);
        return List.of(fechaInicio, fechaFin);
    }


    /**
     * Metodo helper que relaciona los cfids de tipo ingreso que se encuentran en la jerarquia
     * @param padres lista de los padres
     * @param hijos lista de los hijos
     * @return lista anidada
     */
    private List<Map<String, Object>> unirPadresEHijos(List<Map<String, Object>> padres, List<Map<String, Object>> hijos) {
        Map<String, List<Map<String, Object>>> mapaHijosPorPadre = hijos.stream()
                .map(HashMap::new)
                .collect(Collectors.groupingBy(hijo -> (String) hijo.get("uuidPadre")));

        return padres.stream()
                .map(padre -> {
                    String uuidDelPadreActual = (String) padre.get("UUID");

                    List<Map<String, Object>> susHijos = mapaHijosPorPadre.getOrDefault(uuidDelPadreActual, new ArrayList<>());




                    susHijos.forEach(hijo -> hijo.put("id_dato_cfdi_xml_padre", padre.get("idDatoCfdiXml")));

                    padre.put("cfdis_relacionados", susHijos);
                    padre.put("conteo_relacionados", susHijos.size());

                    return padre;
                })
                .toList();
    }


    /**
     * Metodo helper que hace una lista traida de consulta SQL
     * @param listaOriginal lista padre
     * @return lista modificable
     */
    private List<Map<String, Object>> hacerModificable(List<Map<String, Object>> listaOriginal) {
        return  listaOriginal.stream()
                .map(filaOriginal -> {
                    return (Map<String, Object>) new HashMap<>(filaOriginal);
                })
                .toList();
    }


    /**
     * method auxiliar para que el huerfano tenga la estructura de un Padre (sin hijos).
     */
    private List<Map<String, Object>> prepararHuerfanos(List<Map<String, Object>> lista) {
        List<Map<String, Object>> huerfanos = hacerModificable(lista);
        Map<String, Object> padreNulo = new HashMap<>();
        padreNulo.put("idDatoCfdiXml", null);
        padreNulo.put("UUID", "empty1");
        padreNulo.put("tipo_comprobante", null);
        padreNulo.put("emisor_nombre", null);
        padreNulo.put("emisor_rfc", null);
        padreNulo.put("uso", null);
        padreNulo.put("metodo_pago", null);
        padreNulo.put("forma_pago", null);
        padreNulo.put("importe", null);
        padreNulo.put("moneda", null);
        padreNulo.put("estatus", null);
        padreNulo.put("fecha_emision", "");
        padreNulo.put("conteo_relacionados", null);
        padreNulo.put("cantidadAbonos", null);
        List<Map<String, Object>> listaHuerfanos = new ArrayList<>();
        for (Map<String, Object> map : huerfanos) {
            padreNulo.remove("cuenta_bancaria_id");
            padreNulo.remove("cuenta_bancaria_alias");
            padreNulo.remove("cfdis_relacionados");
            map.put("cuenta_bancaria_id", null);
            map.put("cuenta_bancaria_alias", null);
            map.put("uuidPadre", "empty1");
            padreNulo.put("cfdis_relacionados", List.of(map));
            listaHuerfanos.add(padreNulo);
        }
        return listaHuerfanos.stream()
                .map(h -> {
                    return (Map<String, Object>) new HashMap<>(h);
                })
                .toList();
    }


    /**
     * Method encargado de guardar los registros de pago q no han sido guardados anteriormente y que vienen bien
      * @param listaCompleta lista que contiene la informaciono de los pagos
     */
    @Transactional
    protected void guardarPagos(List<Map<String, Object>> listaCompleta) {
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());

        if (listaCompleta == null || listaCompleta.isEmpty()) {
            return;
        }

        for (Map<String, Object> padre : listaCompleta) {
            if (!padre.containsKey("cfdis_relacionados") || padre.get("cfdis_relacionados") == null) {
                continue;
            }

            List<Map<String, Object>> hijos = (List<Map<String, Object>>) padre.get("cfdis_relacionados");

            for (Map<String, Object> hijo : hijos) {
                if (hijo.get("estatus_vinculacion") != null && hijo.get("estatus_vinculacion").equals("ABONO")){
                    continue;
                }

                Long idPadre = parseToLong(padre.get("idDatoCfdiXml"));
                Long idHijo = parseToLong(hijo.get("idDatoCfdiXml"));
                Long idDetalle = parseToLong(hijo.get("idDetalleXml"));

                Object tipoObj = hijo.get("tipo_comprobante");
                String tipo = (tipoObj != null) ? tipoObj.toString() : "";

                RegistroPago registroPago;


                if ("P".equals(tipo)) {

                    registroPago = registroPagoRepository
                            .findByIdDatoCfdiXmlAndIdDetalleXml(idPadre, idDetalle)
                            .orElse(new RegistroPago());

                    registroPago.setIdDetalleXml(idDetalle);
                    registroPago.setIdDatoCfdiXmlInferior(null);

                } else {
                    registroPago = registroPagoRepository
                            .findByIdDatoCfdiXmlAndIdDatoCfdiXmlInferior(idPadre, idHijo)
                            .orElse(new RegistroPago());

                    registroPago.setIdDatoCfdiXmlInferior(idHijo);
                    registroPago.setIdDetalleXml(null);
                }


                registroPago.setIdUsuarioGeneral(idUsuario);
                registroPago.setIdDatoCfdiXml(idPadre);
//                 registroPago.setIdFormaPago(null);
                registroPago.setMontoPago(parseToBigDecimal(hijo.get("monto")));
                registroPago.setFechaPago(parseToTimestamp(hijo.get("fecha_pago_full")));
                registroPago.setTipoRegistroPago("xml");
                registroPago.setEstatusSat(Integer.parseInt(String.valueOf(hijo.get("estatus_sat"))));
                registroPago.setEstatus(Integer.parseInt(String.valueOf(hijo.get("estatus"))));
                registroPago.setAdvertencia(Integer.parseInt(String.valueOf(hijo.get("advertencia"))));
                RegistroPago guardado = registroPagoRepository.save(registroPago);
                hijo.put("id_registro_pago", guardado.getIdRegistroPago());
            }
        }
    }

    /**
     * Metodos Helper para mapear bien los datos
     * @param obj objeto a parear
     * @return devolucion en su tipo
     */
    private Long parseToLong(Object obj) {
        return obj != null ? Long.valueOf(obj.toString()) : null;
    }
    private BigDecimal parseToBigDecimal(Object obj) {
        return obj != null ? new BigDecimal(obj.toString()) : BigDecimal.ZERO;
    }
    private Timestamp parseToTimestamp(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Timestamp) return (Timestamp) obj;
        try {
            String fechaStr = obj.toString().replace("T", " ");
            if (fechaStr.length() > 19) {
                fechaStr = fechaStr.substring(0, 19);
            }
            return Timestamp.valueOf(fechaStr);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error parseando fecha: {0}", obj);
            return null;
        }
    }





    /**
     * Metodo que cambia el estatus de una factura y lo guarda en cache
     * @param idXMLCambiarEstatus el xml que se cambio el estatus
     * @param estatusNuevo el estatus que se le pondra
     * @param request auxiliar para identificar sesiones
     * @return mapa de estado
     */
    @Override
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer estatusNuevo, HttpServletRequest request) {
        try {
            Integer estatusAnterior = obtenerEstatusAnterior(idXMLCambiarEstatus);

            if (estatusAnterior != null) {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, estatusAnterior, estatusNuevo, request);
            } else {
                cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, null, estatusNuevo, request);
            }

            logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
            return MAP_EXITO;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
    }

    /**
     * Obtiene el estatus que tenia una factura en Redis
     * @param idFactura dato
     * @return estatus anterior
     */
    private Integer obtenerEstatusAnterior(Long idFactura) {
        int[] estatusConocidos = {0, 1, 2, 3, 4};
        for (int estatus : estatusConocidos) {
            if (cacheTemporalRedis.contieneIdEnEstatus(idFactura, estatus)) {
                return estatus;
            }
        }
        return null;
    }


    /**
     * Metodo que devuelve la lista de cuentas bancarias que tiene la empresa en un pageable
     * @param page el numero de pagina a consultar
     * @return la pagina consultada
     */
    public Map<String, Object> obtenerCuentasBancarias(int page) {
        Pageable pageable = PageRequest.of(page, 10);
        Page<Map<String, Object>> pageCuentasBancarias = registroPagoRepository.obtenerCuentasBancarias(pageable);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("total_paginas", pageCuentasBancarias.getTotalPages());
        respuesta.put("contenido", pageCuentasBancarias.getContent());
        respuesta.put("total_elementos", pageCuentasBancarias.getTotalElements());
        respuesta.put("pagina_actual", page);
        return respuesta;
    }

    @Override
    public Map<String, Object> guardarCambios(GuardadoRegistroPagoDTO guardadoRegistroPagoDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        try{
            Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
            respuesta.put("Cambios en cuentas bancarias: ",  guardarCambiosCuentas(guardadoRegistroPagoDTO.getCambioCuenta(),  idUsuario));
            respuesta.put("Altas de abonos: ", darAltaAbono(guardadoRegistroPagoDTO.getAltaAbono(), idUsuario));
            respuesta.put("Cambio de estatus: ", cambiarStatus(guardadoRegistroPagoDTO.getCambioEstatus()));
            respuesta.put("Vinculacion: ", vincularCFDIs(guardadoRegistroPagoDTO.getVinculacion(), idUsuario));



            return respuesta;
        } catch (Exception e){
            return MAP_ERROR_INESPERADO;
        }

    }


    private Map<String, Object> guardarCambiosCuentas(List<GuardadoRegistroPagoDTO.CambioCuentaDTO> cambioCuentas, Long idUsuario) {
        Map<String, Object> respuesta = new HashMap<>();

        for (GuardadoRegistroPagoDTO.CambioCuentaDTO cambio : cambioCuentas) {
            Long idDatoPadre = cambio.getId_dato_cfdi_xml_padre();
            Long idDetalle = cambio.getId_detalle();

            RegistroPago registroPago;

            registroPago = registroPagoRepository.findByIdDatoCfdiXmlAndIdDetalleXml(idDatoPadre, idDetalle)
                    .orElse(new RegistroPago());

            if (registroPago.getIdRegistroPago() == null) {
                respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
                respuesta.put(KEY_RESULTADO + idDetalle, "Pago no encontrado para detalle: " + idDetalle);
                continue;
            }
            registroPago.setIdDetalleXml(idDetalle);
            registroPago.setIdDatoCfdiXmlInferior(null);
            registroPago.setIdUsuarioGeneral(idUsuario);
            registroPago.setIdFormaPago(cambio.getId_forma_pago());
            registroPago.setIdCuentaBancaria(cambio.getId_cuenta_bancaria());
            registroPago.setAdvertencia(cambio.getAdvertencia());
            registroPago.setTipoRegistroPago("XML");

            registroPagoRepository.save(registroPago);
        }

        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }


    private Map<String, Object> darAltaAbono(List<GuardadoRegistroPagoDTO.AltaAbonoDTO> altaAbonos, Long idUsuario ) {
        Map<String, Object> respuesta = new HashMap<>();
        for (GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbono : altaAbonos) {
            try {

                // MAPEO
                Long idDatoPadre = altaAbono.getId_dato_cfdi_xml_padre();
                Long idCuentaBancaria = altaAbono.getId_cuenta_bancaria();
                Timestamp fechaPago = Timestamp.valueOf(altaAbono.getFecha_pago());
                BigDecimal montoPago =  altaAbono.getMonto_pago();
                Integer advertencia = altaAbono.getAdvertencia();


                // CREACION
                RegistroPago registroPago = new  RegistroPago();
                registroPago.setIdUsuarioGeneral(idUsuario);


                registroPago.setIdDatoCfdiXml(idDatoPadre);
                registroPago.setIdCuentaBancaria(idCuentaBancaria);
                registroPago.setFechaPago(fechaPago);
                registroPago.setMontoPago(montoPago);
                registroPago.setAdvertencia(advertencia);
                registroPago.setTipoRegistroPago("Abono");
                registroPago.setEstatus(1);
                registroPago.setEstatusSat(1);

                registroPagoRepository.save(registroPago);

            } catch (Exception e) {
                respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
                respuesta.put(KEY_MENSAJE, e.getMessage());

            }
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    private Map<String,  Object> cambiarStatus(List<GuardadoRegistroPagoDTO.CambioEstatusDTO> cambiosEstatus) {
        Map<String, Object> respuesta = new HashMap<>();
        for(GuardadoRegistroPagoDTO.CambioEstatusDTO cambioEstatus : cambiosEstatus) {
            try {
                Integer estatus = cambioEstatus.getEstatus();
                Long idRegistroPago = cambioEstatus.getId_registro_pago();
                registroPagoRepository.cambiarEstatus(estatus, idRegistroPago);
            } catch (Exception e) {
                respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
                respuesta.put(KEY_MENSAJE, e.getMessage());
            }
        }

        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    private Map<String, Object> vincularCFDIs(List<GuardadoRegistroPagoDTO.VinculacionDTO> vinculaciones, Long idUsuario) {
        Map<String, Object> respuesta = new HashMap<>();

        for (GuardadoRegistroPagoDTO.VinculacionDTO vinculacion : vinculaciones) {
             Long idDatoPadre = vinculacion.getId_dato_cfdi_xml();
             Long idRegistroPago = vinculacion.getId_registro_pago();
             Timestamp fechaPago = Timestamp.valueOf(vinculacion.getFecha_pago());
             List<Long> idsAsociados = vinculacion.getCfdis_vinculados();

             List<RegistroPago> registrosEncontrados = registroPagoRepository.obtenerRegistrosPago(idsAsociados);
             BigDecimal sumatoria = new BigDecimal(0);
             for (RegistroPago registroPago : registrosEncontrados) {
                 sumatoria = sumatoria.add(registroPago.getMontoPago());
             }


             Optional<RegistroPago> abono = registroPagoRepository.findRegistroPagoByIdRegistroPago(idRegistroPago);

            BigDecimal finalSumatoria = sumatoria;
            abono.ifPresent(registroPago -> {
                 if (registroPago.getMontoPago().subtract(finalSumatoria) == BigDecimal.ZERO){



                 }

             });








        }



        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }


    public Map<String, Object> guardarCambios(List<Map<String, Object>> cambios){
        Map<String, Object> respuesta = new HashMap<>();
        try {
            Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
            int contador = 0;
            for (Map<String, Object> cambio : cambios) {
                Long idDatoPadre = parseToLong(cambio.get("id_dato_cfdi_padre"));

                Long idDatoHijo = parseToLong(cambio.get("id_dato_hijo"));   // null = abono, sino, es editable

                String tipo = "XML";
                if (idDatoHijo == null) {  // es un nuevo abono
                    tipo = "Abono";
                }
                BigDecimal monto = parseToBigDecimal(cambio.get("monto_pago"));
                Long idCuentaBancaria = parseToLong(cambio.get("id_cuenta_bancaria"));    // null = efectivo o sin asignar, sino, es cuenta bancaria
                String formaPago =  cambio.get("forma_pago") == null ? null : cambio.get("forma_pago").toString();
                Timestamp fechaPago = parseToTimestamp(cambio.get("fecha_pago"));
                Integer advertencia = Integer.parseInt(cambio.get("advertencia").toString());

                RegistroPago registroPago;
                if ("XML".equals(tipo)) { // esta modificando
                    registroPago = registroPagoRepository .findByIdDatoCfdiXmlAndIdDatoCfdiXmlInferior(idDatoPadre, idDatoHijo).orElse(new RegistroPago());
                    if (registroPago.getIdRegistroPago() == null){ // es nuevo, no se encontro, no pasara
                        respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
                        respuesta.put(KEY_MENSAJE,  MENSAJE_MULTIESTADO);
                        respuesta.put(KEY_RESULTADO + " " + contador, "El registro pago" + idDatoHijo + " no existe en el sistema asociado con la factura " + idDatoPadre);
                        continue;
                    } else {
                        registroPago.setIdDatoCfdiXmlInferior(idDatoHijo);
                        registroPago.setIdFormaPago(null);
                    }

                } else { // esta creando un abono
                    registroPago = new RegistroPago();
                    registroPago.setIdDatoCfdiXmlInferior(null);
                    registroPago.setFechaPago(fechaPago);
                    registroPago.setMontoPago(monto);
                    registroPago.setEstatus(1);
                    registroPago.setEstatusSat(1);
                }
                registroPago.setIdUsuarioGeneral(idUsuario);
                registroPago.setIdDatoCfdiXml(idDatoPadre);
                registroPago.setIdFormaPago(formaPago);
                registroPago.setIdCuentaBancaria(idCuentaBancaria);
                registroPago.setTipoRegistroPago(tipo);
                registroPago.setAdvertencia(advertencia);

                registroPagoRepository.save(registroPago);

                logger.log(Level.INFO, "Registro Pago registrado: {0}", registroPago.getTipoRegistroPago());
                contador++;
            }

//            guardarEstatus

            logger.log(Level.INFO, "SE REALIZARON {0} CAMBIOS", contador);

            if (respuesta.isEmpty()) {
                return MAP_EXITO;
            } else {
                return respuesta;
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al guardar cambios.", e);
            return MAP_ERROR_INESPERADO;

        }
    }
























}