package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs.GuardadoRegistroPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs.InfoPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;


@Service
public class RegistroPagoServiceImpl implements RegistroPagoService {

    private final RegistroPagoRepository registroPagoRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final DetallesXMLRepository detallesXMLRepository;

    Logger logger = Logger.getLogger(RegistroPagoServiceImpl.class.getName());

    @Autowired
    public RegistroPagoServiceImpl(RegistroPagoRepository registroPagoRepository,
                                   DetallesXMLRepository detallesXMLRepository,
                                   DatosCFDIXMLRepository datosCFDIXMLRepository) {
        this.registroPagoRepository = registroPagoRepository;
        this.detallesXMLRepository = detallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
    }

    /**
     * Metodo que se encarga de devolver la lista de facturas
     * <p>
     * Se calcula el paginado y el mapeo de filtros
     * se obtiene la lista de los padres que coincidan parcialmente con los filtros
     * Se obtienen los hijos y los abonos que coincidan con los padres y ademas los filtros
     * Se unen todos los hijos con sus respectivos padres
     * Se obtienen los huerfanos  que coincidan con los filtros y se añaden si es la ultima paginacion
     *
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

        int page = filtrosMap.get("page") != null ? ((Number) filtrosMap.get("page")).intValue() : 0;
        int size = 50;

        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String metodo = (String) filtrosMap.get("metodo");
        String forma = (String) filtrosMap.get("forma");

        // 1. CALCULAR PAGINACIÓN
        long totalPadres = registroPagoRepository.contarTotalPadres(uso, metodo, forma, emisor);

        int ultimaPaginaDePadres = (totalPadres == 0) ? 0 : (int) ((totalPadres - 1) / size);
        if (page > ultimaPaginaDePadres) {
            return new ArrayList<>();
        }

        // 2. OBTENER PADRES
        List<Map<String, Object>> listaXml = new ArrayList<>();

        if (totalPadres > 0) {
            Pageable pageable = PageRequest.of(page, size);
            List<Map<String, Object>> listaOriginal = registroPagoRepository.obtenerListaXML(
                    uso, metodo, forma, emisor, pageable);
            listaXml = hacerModificable(listaOriginal);
        }

        // 3. PROCESAR HIJOS
        List<Map<String, Object>> listaTodosLosHijos = new ArrayList<>();

        if (!listaXml.isEmpty()) {
            List<String> listaUuidsPadres = listaXml.stream()
                    .map(p -> (String) p.get("UUID"))
                    .filter(Objects::nonNull)
                    .toList();

            if (!listaUuidsPadres.isEmpty()) {
                List<Map<String, Object>> hijos = registroPagoRepository.obtenerHijosXML(listaUuidsPadres, forma, emisor);
                List<Map<String, Object>> abonos = registroPagoRepository.obtenerAbonos(listaUuidsPadres, forma, emisor);

                listaTodosLosHijos.addAll(hijos);
                listaTodosLosHijos.addAll(abonos);
            }
        }

        // 4. UNIR
        List<Map<String, Object>> listaFinal = new ArrayList<>(unirPadresEHijos(listaXml, listaTodosLosHijos));

        // 5. HUERFANOS
        if (page == ultimaPaginaDePadres) {
            List<Map<String, Object>> listaHuerfanos = registroPagoRepository.obtenerHuerfanos(forma, emisor, uso, metodo);

            if (!listaHuerfanos.isEmpty()) {
                List<Map<String, Object>> huerfanosProcesados = prepararHuerfanos(listaHuerfanos);
                listaFinal.addAll(huerfanosProcesados);
            }
        }
        return listaFinal;
    }

    /**
     * Metodo helper que relaciona los cfids de tipo ingreso que se encuentran en la jerarquia
     *
     * @param padres lista de los padres
     * @param hijos  lista de los hijos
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
     *
     * @param listaOriginal lista padre
     * @return lista modificable
     */
    private List<Map<String, Object>> hacerModificable(List<Map<String, Object>> listaOriginal) {
        return listaOriginal.stream()
                .map(filaOriginal ->
                    (Map<String, Object>) new HashMap<>(filaOriginal)
                )
                .toList();
    }

    /**
     * method auxiliar para que el huerfano tenga la estructura de un Padre (sin hijos).
     */
    private List<Map<String, Object>> prepararHuerfanos(List<Map<String, Object>> lista) {
        int contador = 1;
        List<Map<String, Object>> listaResultado = new ArrayList<>();

        for (Map<String, Object> huerfanoOriginal : lista) {

            Map<String, Object> padreFicticio = new HashMap<>();

            String uuidFicticio = "empty" + contador;
            padreFicticio.put("idDatoCfdiXml", null);
            padreFicticio.put("UUID", uuidFicticio);
            padreFicticio.put("tipo_comprobante", null);
            padreFicticio.put("emisor_nombre", null);
            padreFicticio.put("emisor_rfc", null);
            padreFicticio.put("uso", null);
            padreFicticio.put("metodo_pago", null);
            padreFicticio.put("forma_pago", null);
            padreFicticio.put("importe", null);
            padreFicticio.put("moneda", null);
            padreFicticio.put("estatus", null);
            padreFicticio.put("fecha_emision", "");
            padreFicticio.put("conteo_relacionados", 1);
            padreFicticio.put("cantidadAbonos", 0);
            Map<String, Object> hijoProcesado = new HashMap<>(huerfanoOriginal);
            hijoProcesado.put("uuidPadre", uuidFicticio);
            hijoProcesado.put("cuenta_bancaria_id", null);
            hijoProcesado.put("cuenta_bancaria_alias", null);
            padreFicticio.put("cfdis_relacionados", List.of(hijoProcesado));
            listaResultado.add(padreFicticio);

            contador++;
        }

        return listaResultado;
    }

    /**
     * Metodo que devuelve la lista de cuentas bancarias que tiene la empresa en un pageable
     *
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

    /**
     * Metodo que permite guardar los cambios registrados en el submódulo
     * Ejecuta cada acción del json y la respuesta la añade a un mapa para poder realizar las acciones individualmente sin afectar a las demás
     *
     * @param guardadoRegistroPagoDTO Objeto especial para el guardado
     * @return mapa de estados multiple por acción
     */
    @Transactional
    @Override
    public Map<String, Object> guardarCambios(GuardadoRegistroPagoDTO guardadoRegistroPagoDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        respuesta.put("Vinculacion: ", vincularCFDIs(guardadoRegistroPagoDTO.getVinculacion(), idUsuario, datosPadre));
        respuesta.put("Altas de abonos: ", darAltaAbono(guardadoRegistroPagoDTO.getAltaAbono(), idUsuario, datosPadre));
        respuesta.put("Cambios en cuentas bancarias: ", guardarCambiosCuentas(guardadoRegistroPagoDTO.getCambioCuenta(), idUsuario, datosPadre));
        respuesta.put("Cambio de estatus: ", cambiarStatus(guardadoRegistroPagoDTO.getCambioEstatus(), idUsuario, datosPadre));
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    /**
     * Se realiza el cambio de cuentas, se mapea el json, se verifica que los datos a mover si existen
     * Actualiza o crea el Registro de pago para que tenga asignada la cuenta bancaria que el usuario le dio
     *
     * @param cambioCuentas DTO especial que contiene la información necesaria para guardar la cuenta
     * @param idUsuario     usuario que realizo la acción
     * @return mapa de estado
     */
    private Map<String, Object> guardarCambiosCuentas(List<GuardadoRegistroPagoDTO.CambioCuentaDTO> cambioCuentas,
                                                      Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();

        for (GuardadoRegistroPagoDTO.CambioCuentaDTO cambio : cambioCuentas) {
            try {
                procesarUnicoCambioCuenta(cambio, idUsuario, datosPadre);
            } catch (IllegalArgumentException e) {
                respuesta.put("Error_" + cambio.getId_detalle(), e.getMessage());
                if (e.getMessage().startsWith("Error de integridad")) {
                    respuesta.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                    respuesta.put(KEY_MENSAJE, e.getMessage());
                }
            }
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    private void procesarUnicoCambioCuenta(GuardadoRegistroPagoDTO.CambioCuentaDTO cambio, Long idUsuario, List<Long> datosPadre) {
        Long idDatoPadre = cambio.getId_dato_cfdi_xml_padre();
        Long idDetalle = cambio.getId_detalle();

        if (!datosCFDIXMLRepository.existsById(idDatoPadre) || !detallesXMLRepository.existsById(idDetalle)) {
            throw new IllegalArgumentException("Error de integridad: No existe el CFDI Padre (" + idDatoPadre + ") o el Detalle (" + idDetalle + ")");
        }

        RegistroPago registroPago = registroPagoRepository.findByIdDatoCfdiXmlAndIdDetalleXml(idDatoPadre, idDetalle)
                .orElse(new RegistroPago());

        if (registroPago.getIdRegistroPago() == null) {
            InfoPagoDTO info = registroPagoRepository.obtenerInfoPago(idDatoPadre, idDetalle);

            if (info == null) {
                throw new IllegalArgumentException("No existe información en la BD para InfoPago. Padre: " + idDatoPadre);
            }

            registroPago.setIdDatoCfdiXml(idDatoPadre);
            registroPago.setIdDetalleXml(idDetalle);
            registroPago.setEstatus(1);
            registroPago.setEstatusSat(info.getEstatusSat());
            registroPago.setMontoPago(info.getMonto());
            registroPago.setFechaPago(info.getFechaPagoFull());
        }

        registroPago.setIdDatoCfdiXmlInferior(null);
        registroPago.setIdUsuarioGeneral(idUsuario);
        registroPago.setIdFormaPago(cambio.getId_forma_pago());
        registroPago.setIdCuentaBancaria(cambio.getId_cuenta_bancaria());
        registroPago.setAdvertencia(cambio.getAdvertencia());
        registroPago.setTipoRegistroPago("XML");
        registroPagoRepository.save(registroPago);
        if(!datosPadre.contains(idDatoPadre)){
            datosPadre.add(idDatoPadre);
        }
    }

    /**
     * Metodo usado para dar de alta o editar un abono
     * Se mapean los datos del JSON
     * Se decide si es actualización o crea el abono
     *
     * @param altaAbonos objeto con los datos necesarios para los abonos
     * @param idUsuario  usuario que crea el registro
     * @return mapa de estado
     */
    private Map<String, Object> darAltaAbono(List<GuardadoRegistroPagoDTO.AltaAbonoDTO> altaAbonos,
                                             Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();
        for (GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbono : altaAbonos) {
            try {

                // MAPEO
                Long idDatoPadre = altaAbono.getId_dato_cfdi_xml_padre();
                Long idCuentaBancaria = altaAbono.getId_cuenta_bancaria();
                Timestamp fechaPago = Timestamp.valueOf(altaAbono.getFecha_pago());
                BigDecimal montoPago = altaAbono.getMonto_pago();
                Integer advertencia = altaAbono.getAdvertencia();
                Long idRegistroPago = altaAbono.getId_registro_pago();

                // CREACION o CAPTURA
                RegistroPago registroPago;
                if (idRegistroPago == null) { // Es un nuevo abono
                    registroPago = new RegistroPago();
                    registroPago.setIdUsuarioGeneral(idUsuario);
                    registroPago.setIdDatoCfdiXml(idDatoPadre);
                    registroPago.setIdCuentaBancaria(idCuentaBancaria);
                    registroPago.setFechaPago(fechaPago);
                    registroPago.setMontoPago(montoPago);
                    registroPago.setAdvertencia(advertencia);
                    registroPago.setTipoRegistroPago("Abono");
                    registroPago.setEstatus(1);
                    registroPago.setEstatusSat(1);
                } else {  // Se editara el abono
                    registroPago = registroPagoRepository.findRegistroPagoByIdRegistroPago(idRegistroPago)
                            .orElseThrow(() -> new EntityNotFoundException("Abono " + idRegistroPago + "no encontrado en la DB"));
                    registroPago.setIdCuentaBancaria(idCuentaBancaria);
                    registroPago.setFechaPago(fechaPago);
                    registroPago.setMontoPago(montoPago);
                }

                registroPagoRepository.save(registroPago);
                if(!datosPadre.contains(idDatoPadre)){
                    datosPadre.add(idDatoPadre);
                }
            } catch (Exception e) {
                respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
                respuesta.put(KEY_MENSAJE, e.getMessage());
            }
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    /**
     * Metodo encargado de cambiar el estatus de algun cfdi de tipo Pago
     * Se mapea el json
     * Se crea o actualiza el registro de pago
     *
     * @param cambiosEstatus objeto con los datos necesarios para el cambio de cuenta
     * @param idUsuario      usuario que crea el registro
     * @return mapa de estado
     */
    private Map<String, Object> cambiarStatus(List<GuardadoRegistroPagoDTO.CambioEstatusDTO> cambiosEstatus,
                                              Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();
        for (GuardadoRegistroPagoDTO.CambioEstatusDTO cambio : cambiosEstatus) {
            // MAPEO
            Long idDatoPadre = cambio.getId_dato_cfdi_xml_padre();
            Long idDetalle = cambio.getId_detalle();
            Integer nuevoEstatus = cambio.getEstatus();

            try {
                // CREACION O ACTUALIZACION
                RegistroPago registroPago = registroPagoRepository.findByIdDatoCfdiXmlAndIdDetalleXml(idDatoPadre, idDetalle)
                        .orElse(new RegistroPago());

                if (registroPago.getIdRegistroPago() == null) {
                    InfoPagoDTO infoPago = registroPagoRepository.obtenerInfoPago(idDatoPadre, idDetalle);

                    if (infoPago == null) {
                        respuesta.put(KEY_RESULTADO + idDetalle, "Error: No se encontró información base (CFDI/Pago) para el padre " + idDatoPadre);
                        continue;
                    }

                    registroPago.setIdDatoCfdiXml(idDatoPadre);
                    registroPago.setIdDetalleXml(idDetalle);
                    registroPago.setIdUsuarioGeneral(idUsuario);
                    registroPago.setMontoPago(infoPago.getMonto());
                    registroPago.setIdFormaPago(infoPago.getFormaPago());
                    registroPago.setIdCuentaBancaria(infoPago.getCuentaBancariaId());
                    registroPago.setFechaPago(infoPago.getFechaPagoFull());
                    registroPago.setTipoRegistroPago("XML");
                    registroPago.setEstatusSat(infoPago.getEstatusSat());
                    registroPago.setAdvertencia(infoPago.getAdvertencia());

                }

                registroPago.setEstatus(nuevoEstatus);


                registroPagoRepository.save(registroPago);
                if(!datosPadre.contains(idDatoPadre)){
                    datosPadre.add(idDatoPadre);
                }
            } catch (Exception e) {
                respuesta.put("Error_Detalle_" + idDetalle, "Fallo al procesar: " + e.getMessage());

            }
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    /**
     * Metodo encargado de vincular cfdis con algun abono
     * @param vinculaciones json con la informacion necesaria para saber que cfdis se van a mapear
     * @param idUsuario usuario que realizo el registro
     * @return mapa de estado
     */
    protected Map<String, Object> vincularCFDIs(List<GuardadoRegistroPagoDTO.VinculacionDTO> vinculaciones,
                                                Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();

        for (GuardadoRegistroPagoDTO.VinculacionDTO vinculacion : vinculaciones) {
            Long idAbonoOriginal = vinculacion.getId_registro_pago();
            Long idDatoPadre = vinculacion.getId_dato_cfdi_xml_padre();

            try {
                validarDatosEntrada(vinculacion);

                List<InfoPagoDTO> infosParaGuardar = new ArrayList<>();
                for (Long idAsociado : vinculacion.getCfdis_para_vincular()) {
                    InfoPagoDTO info = registroPagoRepository.obtenerInfoPago(idDatoPadre, idAsociado);
                    if (info == null) {
                        throw new IllegalStateException("Datos no encontrados para Padre: " + idDatoPadre + " y Detalle: " + idAsociado);
                    }
                    infosParaGuardar.add(info);
                }

                for (InfoPagoDTO info : infosParaGuardar) {
                    RegistroPago nuevoRegistro = new RegistroPago();
                    nuevoRegistro.setIdUsuarioGeneral(idUsuario);
                    nuevoRegistro.setIdDatoCfdiXml(idDatoPadre);
                    nuevoRegistro.setIdDetalleXml(info.getIdDetalleXml());
                    nuevoRegistro.setIdCuentaBancaria(vinculacion.getId_cuenta_bancaria());
                    nuevoRegistro.setIdFormaPago(info.getFormaPago());
                    nuevoRegistro.setMontoPago(info.getMonto());
                    nuevoRegistro.setFechaPago(info.getFechaPagoFull());
                    nuevoRegistro.setTipoRegistroPago("XML");
                    nuevoRegistro.setEstatus(1);
                    nuevoRegistro.setEstatusSat(info.getEstatusSat());
                    nuevoRegistro.setAdvertencia(vinculacion.getAdvertencia());
                    nuevoRegistro.setIdDatoCfdiXmlInferior(null);

                    registroPagoRepository.save(nuevoRegistro);
                }

                eliminarAbonoPrevioSiExiste(idAbonoOriginal);
                if(!datosPadre.contains(idDatoPadre)){
                    datosPadre.add(idDatoPadre);
                }

            } catch (Exception e) {
                String llaveError = "Error_Vinculacion_Abono_" + (idAbonoOriginal != null ? idAbonoOriginal : "NULL");
                respuesta.put(llaveError, e.getMessage());
            }
        }

        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    public Map<String, Object> calcularSaldo(Map<String, Object> respuesta){
        Map<String, Object> response = new HashMap<>(respuesta);
        List<Long> datosPadre = (List<Long>) respuesta.get("Saldo Guardado: ");
        Map<Long, BigDecimal> saldos = new HashMap<>();
        for(Long datoPadre : datosPadre){
            BigDecimal total = registroPagoRepository.getMontoPagoByIdRegistroPago(datoPadre);
            total = total != null ? total : BigDecimal.ZERO;
            BigDecimal montoPagado = datosCFDIXMLRepository.obtenerTotalDatos(datoPadre);
            montoPagado = montoPagado != null ? montoPagado : BigDecimal.ZERO;
            int pagado = esPagado(total, montoPagado) ? 1 : 0;
            datosCFDIXMLRepository.reciboLiquidado(datoPadre, pagado);
            datosCFDIXMLRepository.settearSaldoPagado(total, datoPadre);
            saldos.put(datoPadre, total);
        }
        response.put("Saldo Guardado: ", saldos);
        return response;
    }

    private static final BigDecimal TOLERANCIA = new BigDecimal("1.00");

    private boolean esPagado(BigDecimal totalFactura, BigDecimal totalPagado) {
        if (totalFactura == null) totalFactura = BigDecimal.ZERO;
        if (totalPagado == null) totalPagado = BigDecimal.ZERO;

        // pendiente = total - pagado
        BigDecimal pendiente = totalFactura.subtract(totalPagado).abs();

        // si la diferencia absoluta <= 1.00, ya es pagado
        return pendiente.compareTo(TOLERANCIA) <= 0;
    }


    /**
     *  Mertodo auxiliar que valida que los datos de entrada para vincular sean correctos
     * @param vinculacion json de vinculacion
     */
    private void validarDatosEntrada(GuardadoRegistroPagoDTO.VinculacionDTO vinculacion) {
        if (vinculacion.getCfdis_para_vincular() == null || vinculacion.getCfdis_para_vincular().isEmpty()) {
            throw new IllegalArgumentException("No hay lista de CFDIs/Detalles para vincular.");
        }
    }

    /**
     * Metodo auxiliar que elimina un abono si la vinculacion es exitosa
     * @param idAbonoOriginal el id del abono a eliminar
     */
    private void eliminarAbonoPrevioSiExiste(Long idAbonoOriginal) {
        if (idAbonoOriginal != null) {
            registroPagoRepository.findById(idAbonoOriginal).ifPresent(registroPagoRepository::delete);
        }
    }

    /**
     * Metodo encargado de eliminar de la base de datos un abono especifico
     * @param idRegistroPago id del abono
     * @return mapa de estado
     */
    @Override
    public Map<String, Object> eliminarAbono(Long idRegistroPago) {
        try {
            registroPagoRepository.deleteById(idRegistroPago);
        } catch (Exception e){
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
        return MAP_EXITO;
    }

}