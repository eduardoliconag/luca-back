package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.RegistroPago;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.GuardadoRegistroPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.InfoPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.registrodepago.RegistroPagoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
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
     * Se obtienen los huerfanos que coincidan con los filtros y se anaden si es la ultima paginacion
     *
     * @param filtros que se aplicaran a la consulta SQL
     * @param request para cuestion de servicio
     * @return Lista de facturas y sus hijos
     * @throws JsonProcessingException s
     */
    @Override
    public Paginacion<ObjectNode> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {
        });

        int page = filtrosMap.get("page") != null ? ((Number) filtrosMap.get("page")).intValue() : 0;
        int size = 50;

        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String metodo = (String) filtrosMap.get("metodo");
        String forma = (String) filtrosMap.get("forma");

        Pageable pageable = PageRequest.of(page, size);

        long total = registroPagoRepository.contarTotalPadres(uso, metodo, forma, emisor)
                + registroPagoRepository.contarHuerfanos(forma, emisor, uso, metodo);


        List<Map<String, Object>> listaCombinada = hacerModificable(
                registroPagoRepository.obtenerListaXMLConHuerfanos(
                        uso, metodo, forma, emisor, pageable.getPageSize(), (int) pageable.getOffset()
                )
        );
        List<Map<String, Object>> listaTodosLosHijos = new ArrayList<>();
        if (!listaCombinada.isEmpty()) {
            List<String> listaUuidsPadres = listaCombinada.stream()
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
        List<Map<String, Object>> listaFinal = new ArrayList<>(unirPadresEHijos(listaCombinada, listaTodosLosHijos));
        Page<Map<String, Object>> pageResult = new PageImpl<>(listaFinal, pageable, total);
        return Paginacion.paginacion(pageResult.map(mapper::valueToTree));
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

                    if(padre.getOrDefault("origen_consulta", "").equals("HUERFANO")){
                       return prepararHuerfanos(padre);
                    } else {
                        List<Map<String, Object>> susHijos = mapaHijosPorPadre.getOrDefault(uuidDelPadreActual, new ArrayList<>());
                        susHijos.forEach(hijo -> hijo.put("id_dato_cfdi_xml_padre", padre.get("idDatoCfdiXml")));
                        padre.put("cfdis_relacionados", susHijos);
                        padre.put("conteo_relacionados", susHijos.size());

                        return padre;
                    }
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
    private Map<String, Object> prepararHuerfanos(Map<String, Object> padreFicticio) {

        Map<String, Object> huerfanoOriginal = new HashMap<>(padreFicticio);

        String uuidFicticio = "padre_" + huerfanoOriginal.get("UUID");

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

        huerfanoOriginal.put("uuidPadre", uuidFicticio);
        huerfanoOriginal.put("cuenta_bancaria_id", null);
        huerfanoOriginal.put("cuenta_bancaria_alias", null);
        padreFicticio.put("cfdis_relacionados", List.of(huerfanoOriginal));
        return padreFicticio;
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
     * Metodo que permite guardar los cambios registrados en el submodulo
     * Ejecuta cada accion del json y la respuesta la anade a un mapa para poder realizar las acciones individualmente sin afectar a las demas
     *
     * @param guardadoRegistroPagoDTO Objeto especial para el guardado
     * @return mapa de estados multiple por accion
     */
    @Transactional
    @Override
    public Map<String, Object> guardarCambios(GuardadoRegistroPagoDTO guardadoRegistroPagoDTO) {
        return Map.of("mensaje", "No está realizando cambios por separacion de endpoints");
    }

    @Transactional
    @Override
    public Map<String, Object> vincularXML(GuardadoRegistroPagoDTO.VinculacionDTO vinculacionDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        respuesta.put("Vinculacion: ", vincularCFDIs(vinculacionDTO, idUsuario, datosPadre));
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    @Transactional
    @Override
    public Map<String, Object> altaAbono(GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbonoDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        respuesta.put("Altas de abonos: ", darAltaAbono(altaAbonoDTO, idUsuario, datosPadre));
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    @Transactional
    @Override
    public Map<String, Object> guardarCuentaBancaria(GuardadoRegistroPagoDTO.CambioCuentaDTO cambioCuentaDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        respuesta.put("Cambios en cuentas bancarias: ", guardarCambiosCuentas(cambioCuentaDTO, idUsuario, datosPadre));
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    @Transactional
    @Override
    public Map<String, Object> limpiarCuentasBancarias(List<GuardadoRegistroPagoDTO.CambioCuentaDTO> cambiosCuentaDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        cambiosCuentaDTO.forEach(cambios -> cambios.setIdCuentaBancaria(null));

        List<Map<String, Object>> respuestaCambios = new ArrayList<>();
        cambiosCuentaDTO.forEach(cambioCuentaDTO -> respuestaCambios.add(guardarCambiosCuentas(cambioCuentaDTO, idUsuario, datosPadre)));



        respuesta.put("Cambios en cuentas bancarias: ", respuestaCambios);
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    @Transactional
    @Override
    public Map<String, Object> cambiarEstatusXML(GuardadoRegistroPagoDTO.CambioEstatusDTO cambioEstatusDTO) {
        Map<String, Object> respuesta = new HashMap<>();
        List<Long> datosPadre = new ArrayList<>();
        Long idUsuario = registroPagoRepository.obtenerIdByEmail(TenantContext.getCurrentUser());
        respuesta.put("Cambio de estatus: ", cambiarStatus(cambioEstatusDTO, idUsuario, datosPadre));
        respuesta.put("Saldo Guardado: ", datosPadre);
        String respuetaString = respuesta.toString();
        logger.log(Level.INFO, respuetaString);
        return respuesta;
    }

    /**
     * Se realiza el cambio de cuentas, se mapea el json, se verifica que los datos a mover si existen
     * Actualiza o crea el Registro de pago para que tenga asignada la cuenta bancaria que el usuario le dio
     *
     * @param cambio DTO especial que contiene la informacion necesaria para guardar la cuenta
     * @param idUsuario     usuario que realizo la accion
     * @return mapa de estado
     */
    private Map<String, Object> guardarCambiosCuentas(GuardadoRegistroPagoDTO.CambioCuentaDTO cambio,
                                                      Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();

        try {
            procesarUnicoCambioCuenta(cambio, idUsuario, datosPadre);
        } catch (IllegalArgumentException e) {
            respuesta.put("Error_" + cambio.getIdDetalle(), e.getMessage());
            if (e.getMessage().startsWith("Error de integridad")) {
                respuesta.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
                respuesta.put(KEY_MENSAJE, e.getMessage());
            }
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    private void procesarUnicoCambioCuenta(GuardadoRegistroPagoDTO.CambioCuentaDTO cambio, Long idUsuario, List<Long> datosPadre) {
        Long idDatoPadre = cambio.getIdDatoCfdiXmlPadre();
        Long idDetalle = cambio.getIdDetalle();

        if (!datosCFDIXMLRepository.existsById(idDatoPadre) || !detallesXMLRepository.existsById(idDetalle)) {
            throw new IllegalArgumentException("Error de integridad: No existe el CFDI Padre (" + idDatoPadre + ") o el Detalle (" + idDetalle + ")");
        }

        RegistroPago registroPago = registroPagoRepository.findByIdDatoCfdiXmlAndIdDetalleXml(idDatoPadre, idDetalle)
                .orElse(new RegistroPago());

        if (registroPago.getIdRegistroPago() == null) {
            InfoPagoDTO info = registroPagoRepository.obtenerInfoPago(idDatoPadre, idDetalle);

            if (info == null) {
                throw new IllegalArgumentException("No existe informacion en la BD para InfoPago. Padre: " + idDatoPadre);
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
        registroPago.setIdFormaPago(cambio.getIdFormaPago());
        registroPago.setIdCuentaBancaria(cambio.getIdCuentaBancaria());
        registroPago.setAdvertencia(cambio.getAdvertencia());
        registroPago.setTipoRegistroPago("XML");
        registroPago.setEstatus(cambio.getIdCuentaBancaria() == null ? 0 : 1);
        registroPagoRepository.save(registroPago);
        if (!datosPadre.contains(idDatoPadre)) {
            datosPadre.add(idDatoPadre);
        }
    }

    /**
     * Metodo usado para dar de alta o editar un abono
     * Se mapean los datos del JSON
     * Se decide si es actualizacion o crea el abono
     *
     * @param altaAbono objeto con los datos necesarios para el abono
     * @param idUsuario  usuario que crea el registro
     * @return mapa de estado
     */
    private Map<String, Object> darAltaAbono(GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbono,
                                             Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();
        try {

            Long idDatoPadre = altaAbono.getIdDatoCfdiXmlPadre();
            Long idCuentaBancaria = altaAbono.getIdCuentaBancaria();
            Timestamp fechaPago = Timestamp.valueOf(altaAbono.getFechaPago());
            BigDecimal montoPago = altaAbono.getMontoPago();
            Integer advertencia = altaAbono.getAdvertencia();
            Long idRegistroPago = altaAbono.getIdRegistroPago();

            RegistroPago registroPago;
            if (idRegistroPago == null) {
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
            } else {
                registroPago = registroPagoRepository.findRegistroPagoByIdRegistroPago(idRegistroPago)
                        .orElseThrow(() -> new EntityNotFoundException("Abono " + idRegistroPago + "no encontrado en la DB"));
                registroPago.setIdCuentaBancaria(idCuentaBancaria);
                registroPago.setFechaPago(fechaPago);
                registroPago.setMontoPago(montoPago);
            }

            registroPagoRepository.save(registroPago);
            if (!datosPadre.contains(idDatoPadre)) {
                datosPadre.add(idDatoPadre);
            }
        } catch (Exception e) {
            respuesta.put(KEY_ESTATUS, CODIGO_MULTIESTADO);
            respuesta.put(KEY_MENSAJE, e.getMessage());
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    /**
     * Metodo encargado de cambiar el estatus de algun cfdi de tipo Pago
     * Se mapea el json
     * Se crea o actualiza el registro de pago
     *
     * @param cambio objeto con los datos necesarios para el cambio de cuenta
     * @param idUsuario      usuario que crea el registro
     * @return mapa de estado
     */
    private Map<String, Object> cambiarStatus(GuardadoRegistroPagoDTO.CambioEstatusDTO cambio,
                                              Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();
        Long idDatoPadre = cambio.getIdDatoCfdiXmlPadre();
        Long idDetalle = cambio.getIdDetalle();
        Integer nuevoEstatus = cambio.getEstatus();

        try {
            RegistroPago registroPago = registroPagoRepository.findByIdDatoCfdiXmlAndIdDetalleXml(idDatoPadre, idDetalle)
                    .orElse(new RegistroPago());

            if (registroPago.getIdRegistroPago() == null) {
                InfoPagoDTO infoPago = registroPagoRepository.obtenerInfoPago(idDatoPadre, idDetalle);

                if (infoPago == null) {
                    respuesta.put(KEY_RESULTADO + idDetalle, "Error: No se encontro informacion base (CFDI/Pago) para el padre " + idDatoPadre);
                    return respuesta;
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
            if (!datosPadre.contains(idDatoPadre)) {
                datosPadre.add(idDatoPadre);
            }
        } catch (Exception e) {
            respuesta.put("Error_Detalle_" + idDetalle, "Fallo al procesar: " + e.getMessage());
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    /**
     * Metodo encargado de vincular cfdis con algun abono
     * @param vinculacion json con la informacion necesaria para saber que cfdis se van a mapear
     * @param idUsuario usuario que realizo el registro
     * @return mapa de estado
     */
    protected Map<String, Object> vincularCFDIs(GuardadoRegistroPagoDTO.VinculacionDTO vinculacion,
                                                Long idUsuario, List<Long> datosPadre) {
        Map<String, Object> respuesta = new HashMap<>();

        Long idAbonoOriginal = vinculacion.getIdRegistroPago();
        Long idDatoPadre = vinculacion.getIdDatoCfdiXmlPadre();

        try {
            validarDatosEntrada(vinculacion);

            List<InfoPagoDTO> infosParaGuardar = new ArrayList<>();
            for (Long idAsociado : vinculacion.getCfdisParaVincular()) {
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
                nuevoRegistro.setIdCuentaBancaria(vinculacion.getIdCuentaBancaria());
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
            if (!datosPadre.contains(idDatoPadre)) {
                datosPadre.add(idDatoPadre);
            }

        } catch (Exception e) {
            String llaveError = "Error_Vinculacion_Abono_" + (idAbonoOriginal != null ? idAbonoOriginal : "NULL");
            respuesta.put(llaveError, e.getMessage());
        }
        return respuesta.isEmpty() ? MAP_EXITO : respuesta;
    }

    public Map<String, Object> calcularSaldo(Map<String, Object> respuesta) {
        Map<String, Object> response = new HashMap<>(respuesta);
        List<Long> datosPadre = (List<Long>) respuesta.get("Saldo Guardado: ");
        Map<Long, BigDecimal> saldos = new HashMap<>();
        for (Long datoPadre : datosPadre) {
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

        BigDecimal pendiente = totalFactura.subtract(totalPagado).abs();

        return pendiente.compareTo(TOLERANCIA) <= 0;
    }


    /**
     *  Mertodo auxiliar que valida que los datos de entrada para vincular sean correctos
     * @param vinculacion json de vinculacion
     */
    private void validarDatosEntrada(GuardadoRegistroPagoDTO.VinculacionDTO vinculacion) {
        if (vinculacion.getCfdisParaVincular() == null || vinculacion.getCfdisParaVincular().isEmpty()) {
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
        } catch (Exception e) {
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
        return MAP_EXITO;
    }

}
