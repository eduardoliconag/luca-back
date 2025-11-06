package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ClavesProductosServiciosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ExportacionDetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class DetallesXMLServiceImpl implements DetallesXMLService {

    private final DetallesXMLRepository detallesXMLRepository;
    private final ExportacionDetallesXMLRepository exportacionDetallesXMLRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final ClavesProductosServiciosRepository clavesProductosServiciosRepository;
    private final ArchivoRepository archivoRepository;
    private final DetallesXMLServiceImpl detallesXMLServiceImplProxy;
    private final CacheTemporalRedis cacheTemporalRedis;

    Logger logger = Logger.getLogger(DetallesXMLServiceImpl.class.getName());

    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository,
                                  ExportacionDetallesXMLRepository exportacionDetallesXMLRepository,
                                  DatosCFDIXMLRepository datosCFDIXMLRepository,
                                  ClavesProductosServiciosRepository clavesProductosServiciosRepository,
                                  ArchivoRepository archivoRepository, CacheTemporalRedis
                                              cacheTemporalRedis) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.exportacionDetallesXMLRepository = exportacionDetallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.clavesProductosServiciosRepository = clavesProductosServiciosRepository;
        this.archivoRepository = archivoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.detallesXMLServiceImplProxy = this;
    }

    /**
     * Metodo que procesa los filtros para la búsqueda de detalles de xml para que se pueda hacer la consulta a la base de datos
     *
     * @param filtros el map con los filtros los cuales se deben validar
     * @return la lista de detalles de xml
     */
    public Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {
        });
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo = (String) filtrosMap.get("metodo");
        Integer formaPago = (Integer) filtrosMap.get("formaPago");
        String producto = (String) filtrosMap.get("nombre");
        Integer centro = (Integer) filtrosMap.get("centro");
        int page = filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;
        String ejercicio = (String) filtrosMap.get("ejercicio");
        String periodo = (String) filtrosMap.get("periodo");
        String diaEmision = (String) filtrosMap.get("emision");
        String diaTimbrado = (String) filtrosMap.get("timbrado");
        String serieFolio = (String) filtrosMap.get("serieFolio");
        String fechaEmision;
        String fechaTimbrado;
        boolean esEmision = diaEmision != null;
        boolean filtrarNulos = false;
        String serie = null;
        String folio = null;
        if (filtrosMap.containsKey(EXPORTACIONDETALLESXML_SERIE_FOLIO) && filtrosMap.get(EXPORTACIONDETALLESXML_SERIE_FOLIO) != null) {
            String serieFolioCompleto = filtrosMap.getOrDefault(EXPORTACIONDETALLESXML_SERIE_FOLIO, "").toString();
            String[] seriefolio = serieFolioCompleto.split("-");
            serie = seriefolio[0];
            folio = seriefolio[1];
        }
        /* Lista estatus:
            1 = cancelado
            2 = vigentes
            3 = Todos los estatus */
        Integer estatus;
        switch ((Integer) filtrosMap.getOrDefault("estatus", 1)) {
            case 1 -> estatus = 0;
            case 2 -> estatus = 1;
            case 3 -> estatus = null;
            default -> throw new IllegalStateException("Unexpected estatus: " + filtrosMap.get("estatus"));
        }
        Pageable pageable = PageRequest.of(page, 30); //todo: regresar a 30
        if (esEmision) {
            fechaEmision = diaEmision + "-" + periodo + "-" + ejercicio;
            fechaTimbrado = null;
        }
        else if (diaTimbrado != null) {
            fechaTimbrado = diaTimbrado + "-" + periodo + "-" + ejercicio;
            fechaEmision = null;
        } else{
            fechaEmision = periodo + "-" + ejercicio;
            fechaTimbrado = fechaEmision;
        }
        Page<Map<String, Object>> pageFormateado = detallesXMLRepository.obtenerDetallesXML(fechaEmision, fechaTimbrado, serieFolio, emisor, uso,
                tipo, metodo, formaPago, producto, centro, estatus, filtrarNulos, pageable, serie, folio);

        if (estatus != null && estatus == 1 ) {  // Si desea vigentes
            System.out.println("------------------------------VIGENTES----------------------------------------");
            return adherirXmlTemporales(pageFormateado, 1);
        }

        if (estatus != null && estatus == 0 ) {  // Si desea cancelados
            System.out.println("------------------------------CANCELADOS----------------------------------------");
            return adherirXmlTemporales(pageFormateado, 0);
        }

        if (estatus == null) {  // Si desea todos
            System.out.println("------------------------------TODOS----------------------------------------");
            return adherirXmlTemporales(pageFormateado, 3);
        }

        return pageFormateado;
    }



    /**
     * Metodo el cual pre procesa los detalles de xml y los inserta en una lista pera ser usados en
     * la exportación
     *
     * @param filtro el filtro del año y periodo del cual se desean obtener los detalles
     * @return retorna la lista de detalles que se exportarán
     */
    public List<Map<String, Object>> preprocesamientoCFDI(String filtro) {
        List<Map<String, Object>> detalles = exportacionDetallesXMLRepository.obtenerDetallesPorFecha(filtro);
        List<Map<String, Object>> emisores = new ArrayList<>();
        List<String> emisoresGuardados = new ArrayList<>();

        for (Map<String, Object> detalle : detalles) {
            Map<String, Object> emisorMap = new HashMap<>();
            BigDecimal subtotal = BigDecimal.ZERO;
            BigDecimal descuento = BigDecimal.ZERO;
            BigDecimal impuestoTrasladoIVA = BigDecimal.ZERO;
            BigDecimal impuestoTrasladoIEPS = BigDecimal.ZERO;
            BigDecimal impuestoRetenidoIVA = BigDecimal.ZERO;
            BigDecimal impuestoRetenidoIEPS = BigDecimal.ZERO;
            BigDecimal impuestoRetenidoISR = BigDecimal.ZERO;
            BigDecimal total = BigDecimal.ZERO;
            String emisor = (String) detalle.get(EXPORTACIONDETALLESXML_EMISOR_RFC);
            if (emisoresGuardados.contains(emisor)) continue;
            Byte estatusByte = (Byte) detalle.get(EXPORTACIONDETALLESXML_ESTATUS_XML);
            int estatusXML = estatusByte.intValue(); // Verifica null para evitar NPE
            emisorMap.put(EXPORTACIONDETALLESXML_DESCARTADO, "No");

            switch (estatusXML) {
                case 0 -> emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, "Cancelado");
                case 1 -> emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, "Vigente");
                case 2 -> emisorMap.put(EXPORTACIONDETALLESXML_DESCARTADO, "Si");
                case 3 -> emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, "Verificado");
                case 4 -> {
                    emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, "Cancelado");
                    emisorMap.put(EXPORTACIONDETALLESXML_DESCARTADO, "Si");
                }
                default -> emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, "N/A");
            }

            emisorMap.put(EXPORTACIONDETALLESXML_ADVERTENCIAS, detalle.get(EXPORTACIONDETALLESXML_ADVERTENCIA));
            emisorMap.put(EXPORTACIONDETALLESXML_FECHA_EMISION, detalle.get(EXPORTACIONDETALLESXML_FECHA_EMISION));
            emisorMap.put(EXPORTACIONDETALLESXML_FECHA_TIMBRADO, detalle.get(EXPORTACIONDETALLESXML_FECHA_TIMBRADO));
            emisorMap.put(EXPORTACIONDETALLESXML_SERIE_FOLIO, detalle.get(EXPORTACIONDETALLESXML_SERIE_FOLIO));
            emisorMap.put(EXPORTACIONDETALLESXML_UUID, detalle.get(EXPORTACIONDETALLESXML_UUID));
            emisorMap.put(EXPORTACIONDETALLESXML_EMISOR_RFC, emisor);
            emisorMap.put(EXPORTACIONDETALLESXML_TIPO, detalle.get(EXPORTACIONDETALLESXML_TIPO));
            emisorMap.put(EXPORTACIONDETALLESXML_USO, detalle.get(EXPORTACIONDETALLESXML_USO));
            emisorMap.put(EXPORTACIONDETALLESXML_METODO_PAGO, detalle.get(EXPORTACIONDETALLESXML_METODO_PAGO));
            emisorMap.put(EXPORTACIONDETALLESXML_FORMA_PAGO, detalle.get(EXPORTACIONDETALLESXML_FORMA_PAGO));
            emisorMap.put(EXPORTACIONDETALLESXML_CENTRO_COSTO, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO));
            emisorMap.put(EXPORTACIONDETALLESXML_MONEDA, detalle.get(MONEDA_ID));
            emisorMap.put(EXPORTACIONDETALLESXML_CAMBIO, detalle.get(EXPORTACIONDETALLESXML_CAMBIO));
            emisorMap.put(EXPORTACIONDETALLESXML_SUBTOTAL, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL));
            emisorMap.put(EXPORTACIONDETALLESXML_DESCUENTO, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_LOCAL, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_LOCAL));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_LOCAL, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_LOCAL));
            emisorMap.put(EXPORTACIONDETALLESXML_TOTAL, detalle.get(EXPORTACIONDETALLESXML_TOTAL));

            List<Map<String, Object>> detallesProducto = exportacionDetallesXMLRepository.obtenerDetallesPorEmisor(emisor);
            List<Map<String, Object>> productos = new ArrayList<>();
            if (!detallesProducto.isEmpty()) {
                for (Map<String, Object> detalleProducto : detallesProducto) {
                    Map<String, Object> detalleProductoMap = new HashMap<>();
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_PRODUCTO, detalleProducto.get(EXPORTACIONDETALLESXML_PRODUCTO));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_CENTRO_COSTO, detalleProducto.get(EXPORTACIONDETALLESXML_CENTRO_COSTO));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_MONEDA, detalleProducto.get(MONEDA_ID));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_SUBTOTAL, detalleProducto.get(EXPORTACIONDETALLESXML_SUBTOTAL));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_DESCUENTO, detalleProducto.get(EXPORTACIONDETALLESXML_DESCUENTO));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA, detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS, detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA, detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS, detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR, detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_TOTAL, detalleProducto.get(EXPORTACIONDETALLESXML_TOTAL));
                    subtotal = subtotal.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_SUBTOTAL));
                    descuento = descuento.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_DESCUENTO));
                    impuestoTrasladoIVA = impuestoTrasladoIVA.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA));
                    impuestoTrasladoIEPS = impuestoTrasladoIEPS.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS));
                    impuestoRetenidoIVA = impuestoRetenidoIVA.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA));
                    impuestoRetenidoIEPS = impuestoRetenidoIEPS.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS));
                    impuestoRetenidoISR = impuestoRetenidoISR.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR));
                    total = total.add((BigDecimal) detalleProducto.get(EXPORTACIONDETALLESXML_TOTAL));
                    productos.add(detalleProductoMap);
                }
            }
            emisorMap.put(EXPORTACIONDETALLESXML_SUBTOTAL, subtotal);
            emisorMap.put(EXPORTACIONDETALLESXML_DESCUENTO, descuento);
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA, impuestoTrasladoIVA);
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS, impuestoTrasladoIEPS);
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA, impuestoRetenidoIVA);
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS, impuestoRetenidoIEPS);
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR, impuestoRetenidoISR);
            emisorMap.put(EXPORTACIONDETALLESXML_TOTAL, total);
            emisores.add(emisorMap);
            if (!productos.isEmpty()) emisores.addAll(productos);
            emisoresGuardados.add(emisor);
        }
        return emisores;
    }

    /**
     * Metodo auxiliar para armar el nombre del excel basado en periodo y el ejercicio
     *
     * @param periodo   el mes al que pertenece el archivo
     * @param ejercicio el año al que pertenece el archivo
     * @return retorna un String con el nombre del archivo con el periodo y el ejercicio
     */
    public String armarNombreExcel(String periodo, String ejercicio) {
        String prefijo = "ExportacionXML_";
        Map<String, String> meses = new HashMap<>();
        meses.put("01", "ene");
        meses.put("02", "feb");
        meses.put("03", "mar");
        meses.put("04", "abr");
        meses.put("05", "may");
        meses.put("06", "jun");
        meses.put("07", "jul");
        meses.put("08", "ago");
        meses.put("09", "sep");
        meses.put("10", "oct");
        meses.put("11", "nov");
        meses.put("12", "dic");
        return prefijo + meses.get(periodo) + ejercicio;
    }

    /**
     * Metodo que obtiene multiples archivos excel y los comparte en un solo archivo zip para su descarga
     *
     * @param archivos   la lista de los archivos de excel generados en la exportaciÓn
     * @param nombreBase el nombre base de los archivos
     * @return retorna un ByteArrayInputStream con los archivos comprimidos
     */
    public ByteArrayInputStream comprimirArchivosExcel(List<ByteArrayInputStream> archivos, String nombreBase) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {

            int contador = 1;
            for (ByteArrayInputStream archivo : archivos) {
                String nombreArchivo = nombreBase + "_" + contador + EXTENSION_XLSX;
                ZipEntry zipEntry = new ZipEntry(nombreArchivo);
                zipOutputStream.putNextEntry(zipEntry);

                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = archivo.read(buffer)) != -1) {
                    zipOutputStream.write(buffer, 0, bytesRead);
                }

                zipOutputStream.closeEntry();
                contador++;
            }

            zipOutputStream.finish();
            return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());

        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error al comprimir archivos Excel", e);
            return null;
        }
    }

    /**
     * Metodo que se encarga de llamar a los metodos de verificacionMultiple, cancelados, descartados, vigentes y asignarCentroCosto
     * para el guardado de los datos generados en el almacén digital con respecto a los CFDI
     *
     * @param detallesXML el mpa con toda la información para cambiar el estatus o guardar el centro de costo
     * @return retorna un map con un estado y un mensaje
     */
    @Transactional
    public Map<String, String> mandarAMetodos(Map<String, Object> detallesXML) {
        Map<String, List<Integer>> listaVerificacion = new HashMap<>((Map<String, List<Integer>>) detallesXML.get("verificacionMultiple"));
        List<Integer> listaCancelados = new ArrayList<>((List<Integer>) detallesXML.get("cancelados"));
        List<Integer> listaDescartados = new ArrayList<>((List<Integer>) detallesXML.get("descartados"));
        List<Integer> listaVigentes = new ArrayList<>((List<Integer>) detallesXML.get("vigentes"));
        List<Map<String, Integer>> asignacionCentroCosto = new ArrayList<>((List<Map<String, Integer>>) detallesXML.get("centroCostos"));
        Map<String, String> respuesta = new HashMap<>(evitarDuplicadosEnListas(listaVerificacion.get("verificados"), listaCancelados, listaDescartados));
        if (!respuesta.isEmpty()) return respuesta;
        try {
            asignarCentroCosto(asignacionCentroCosto);
            detallesXMLServiceImplProxy.verificacionMultiple(listaVerificacion);
            detallesXMLServiceImplProxy.cancelados(listaCancelados);
            detallesXMLServiceImplProxy.descartados(listaDescartados);
            detallesXMLServiceImplProxy.deshacerDescarteCancelacionOVinculacion(listaVigentes);

            respuesta.put(KEY_ESTATUS, String.valueOf(CODIGO_EXITO));
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al mandar a los metodos: {}", e.getMessage());
            respuesta.put(KEY_ESTATUS, MENSAJE_ERROR_CONCATENADO_VERIFICACION_MULTIPLE + e.getMessage());
            respuesta.put(KEY_MENSAJE, String.valueOf(CODIGO_ERRORINESPERADO));
        }
        return respuesta;
    }

    /**
     * Metodo que se encarga de asignar el centro de costo a los CFDI
     *
     * @param asignacionCentroCosto la lista con el ID del detalle y el ID del centro de costo a asignar
     */
    public void asignarCentroCosto(List<Map<String, Integer>> asignacionCentroCosto) {
        if (asignacionCentroCosto.isEmpty()) return;

        for (Map<String, Integer> centroCosto : asignacionCentroCosto) {
            Integer idDetalleXML = centroCosto.get("idDetalleXML");
            Integer idCentroCosto = centroCosto.get("idCentroCosto");
            datosCFDIXMLRepository.asignarCentroCosto(idDetalleXML, idCentroCosto);
        }
    }

    /**
     * Metodo que se encarga de cambiar el estatus de los CFDI a verificados
     *
     * @param listaXML la lista con los id de los CFDI cuyo estatus se va a cambiar
     */
    @Transactional
    public void verificacionMultiple(Map<String, List<Integer>> listaXML) {
        if (listaXML == null || listaXML.isEmpty()) return;

        List<Integer> verificados = listaXML.get("verificados");

        if (verificados == null || verificados.isEmpty()) return;

        if (verificados.contains(0)) {
            List<Integer> omitidos = listaXML.get("omitidos");
            if (omitidos != null && !omitidos.isEmpty()) {
                List<Integer> verificacionSinOmitidos = new ArrayList<>(datosCFDIXMLRepository.obtenerListaCFDIConOmitidos(omitidos));
                verificados.addAll(verificacionSinOmitidos);
            } else {
                verificados = new ArrayList<>(datosCFDIXMLRepository.obtenerListaCFDI(verificados));
            }
        }
        for (Integer idDetalleXMl : verificados) {
            int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl);
            if (estatusActual != 1) continue;
            datosCFDIXMLRepository.cambiarEstatus(idDetalleXMl, 3);
        }
    }

    /**
     * Metodo que se encarga de cambiar el estatus de los CFDI a cancelados
     *
     * @param listaCancelados la lista con los id de los CFDI cuyo estatus se va a cambiar
     */
    @Transactional
    public void cancelados(List<Integer> listaCancelados) {
        if (listaCancelados.isEmpty()) return;

        for (Integer idDetalleXMl : listaCancelados) {
            int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl);
            if (estatusActual == 0) continue;
            datosCFDIXMLRepository.cambiarEstatus(idDetalleXMl, 3);
        }
    }

    /**
     * Metodo que se encarga de cambiar el estatus de los CFDI a descartados
     *
     * @param listaDescartados la lista con los id de los CFDI cuyo estatus se va a cambiar
     */
    @Transactional
    public void descartados(List<Integer> listaDescartados) {
        if (listaDescartados.isEmpty()) return;

        for (Integer idDetalleXMl : listaDescartados) {
            int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl);
            if (estatusActual == 2) continue;
            int estatus = estatusActual == 0 ? 4 : 2;
            datosCFDIXMLRepository.cambiarEstatus(idDetalleXMl, estatus);
        }
    }

    /**
     * Metodo que se encarga de cambiar el estatus de los CFDI a vigentes, quitando la cancelacion o el descarte de los CFDI
     *
     * @param listaVigentes la lista con los id de los CFDI cuyo estatus se va a cambiar
     */
    @Transactional
    public void deshacerDescarteCancelacionOVinculacion(List<Integer> listaVigentes) {
        if (listaVigentes.isEmpty()) return;

        for (Integer idDetalleXMl : listaVigentes) {
            int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl);
            if (estatusActual == 1 || estatusActual == 4) continue;
            datosCFDIXMLRepository.cambiarEstatus(idDetalleXMl, 1);
        }
    }

    /**
     * Metodo encargado de verificar que los CFDI se encuentren repetidos entre las listas
     *
     * @param listaVerificacion la lista de CFDI a verificar
     * @param listaCancelados   la lista de CFDI cancelados
     * @param listaDescartados  la lista de CFDI descartados
     * @return un map con el error y el mensaje
     */
    private Map<String, String> evitarDuplicadosEnListas(List<Integer> listaVerificacion, List<Integer> listaCancelados, List<Integer> listaDescartados) {
        Map<String, String> respuesta = new HashMap<>();
        String mensaje;
        Set<Integer> verificacion = new HashSet<>(listaVerificacion);
        Set<Integer> cancelados = new HashSet<>(listaCancelados);
        Set<Integer> descartados = new HashSet<>(listaDescartados);

        respuesta.put(KEY_ERROR, String.valueOf(CODIGO_EXISTENTE));

        Set<Integer> choqueVerificacionCancelados = new HashSet<>(verificacion);
        choqueVerificacionCancelados.retainAll(cancelados);
        if (!choqueVerificacionCancelados.isEmpty()) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_DUPLICACION_VERIFICIACIONMULTIPLE, choqueVerificacionCancelados);
            respuesta.put(KEY_MENSAJE, MENSAJE_ERROR_DUPLICACION_VERIFICIACIONMULTIPLE + choqueVerificacionCancelados);
            return respuesta;
        }

        Set<Integer> choqueVerificacionDescartados = new HashSet<>(verificacion);
        choqueVerificacionDescartados.retainAll(descartados);
        if (!choqueVerificacionDescartados.isEmpty()) {
            mensaje = "ADVERTENCIA: Se encontraron IDs duplicados entre 'verificacionMultiple' y 'descartados': " + choqueVerificacionDescartados;
            logger.log(Level.SEVERE, mensaje);
            respuesta.put(KEY_MENSAJE, mensaje);
            return respuesta;
        }

        Set<Integer> choqueCanceladosDescartados = new HashSet<>(cancelados);
        choqueCanceladosDescartados.retainAll(descartados);
        if (!choqueCanceladosDescartados.isEmpty()) {
            mensaje = "ADVERTENCIA: Se encontraron IDs duplicados entre 'cancelados' y 'descartados': " + choqueCanceladosDescartados;
            logger.log(Level.SEVERE, mensaje);
            respuesta.put(KEY_MENSAJE, mensaje);
            return respuesta;
        }
        return Collections.emptyMap();
    }

    /**
     * Metodo que muestra los datos generales de un CFDI junto con una lista de detalles de los
     * productos o servicios en caso de que existan
     *
     * @param idDetalleXML el ID del xml del cual se desea obtener sus detalles
     * @param filtro       un String que permite filtrar el nombre del producto o servicio
     * @return un map con los detalles del xml junto con los detalles de sus productos
     */
    public Map<String, Object> mostrarDetallesXML(long idDetalleXML, String filtro) {
        DecimalFormat formatoCantidad = new DecimalFormat("0.0000");
        int idDatosCFDI = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        Map<String, Object> cfdi = datosCFDIXMLRepository.obtenerCFDI(idDatosCFDI);
        List<Map<String, Object>> detallesXML = detallesXMLRepository.obtenerListaDetallesXML(idDatosCFDI);

        Map<String, Object> consulta = new HashMap<>();
        consulta.put("fecha", cfdi.get("fecha_emision"));
        consulta.put("emisorRfc", cfdi.get("razon_social") + "-" + cfdi.get("RFC_emisor"));
        consulta.put("uso", cfdi.get("id_catalogo_uso_cfdi"));
        consulta.put("tipo", cfdi.get("tipo_comprobante"));
        consulta.put("metodoPago", cfdi.get("metodo_pago"));
        consulta.put("formaPago", cfdi.get("id_forma_pago"));
        consulta.put(DATOSCFDIXML_TOTAL, cfdi.get(DATOSCFDIXML_TOTAL));
        consulta.put("centroCosto", cfdi.get(DATOSCFDIXML_TOTAL));

        List<Map<String, Object>> productos = new ArrayList<>();
        for (int i = 0; i < detallesXML.size(); i++) {
            Map<String, Object> detalle = new HashMap<>(detallesXML.get(i));
            if (filtro != null &&
                    !detalle.get(DETALLESXML_PRODUCTO).toString().toLowerCase().contains(filtro.toLowerCase())) {
                continue; // No coincide, lo ignoro
            }
            Map<String, Object> producto = new HashMap<>();
            String cantidad = formatoCantidad.format(new BigDecimal(String.valueOf(detalle.get("cantidad"))));
            BigDecimal precioUnitario = new BigDecimal(String.valueOf(detalle.get("precio_unitario")));
            BigDecimal total = new BigDecimal(String.valueOf(detalle.get(DATOSCFDIXML_TOTAL)));
            String claveDescripcion = clavesProductosServiciosRepository.obtenerClaveDescripcion(detalle
                    .get("id_clave_producto_servicio").toString());

            producto.put("#", i + 1);
            producto.put("idDetalleXML", detalle.get("id_detalle_xml"));
            producto.put(DETALLESXML_PRODUCTO, detalle.get(DETALLESXML_PRODUCTO));
            producto.put("claveDescripcion", claveDescripcion);
            producto.put("cantidad", cantidad);
            producto.put("precioU", "$ " + Utilities.formatoPesos.format(precioUnitario));
            producto.put("totalProd", "$ " + Utilities.formatoPesos.format(total));
            producto.put("descuento", detalle.get("descuento"));
            producto.put("centroCosto", detalle.get("id_centro_de_costo"));
            productos.add(producto);
        }
        consulta.put("productos", productos);
        return consulta;
    }

    /**
     * Metodo que busca en la base de datos el xml que se desea descargar
     *
     * @param idDetalleXML el ID del xml que el usuario desea descargar
     * @return retorna la ruta del xml a descargar
     */
    public String descargarXML(Integer idDetalleXML) {
        int idDatosCFDI = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        String uuid = datosCFDIXMLRepository.obtenerIdCatalogoCFDI(idDatosCFDI);
        return archivoRepository.obtenerRutaArchivoPorNombre(uuid + ".xml");
    }

    /**
     * Obtiene los datos de un unico xml, para poder mostrar una pequeña ventana con datos muy generales
     *
     * @param idDetalleXML el id del xml a mostrar
     * @return retorna un map con los datos del xml que se desea mostrar
     */
    public Map<String, Object> obtenerDatosXML(int idDetalleXML) {
        Map<String, Object> datosXml = new HashMap<>(datosCFDIXMLRepository.obtenerDatosVentanaXML(idDetalleXML));
        String tipo = String.valueOf(datosXml.get("tipo"));
        tipo = switch (tipo) {
            case "I" -> "Ingreso";
            case "E" -> "Egreso";
            case "P" -> "Pago";
            default -> "N/A";
        };

        datosXml.put("tipo", tipo);
        BigDecimal total = (BigDecimal) datosXml.get(DATOSCFDIXML_TOTAL);
        String moneda = String.valueOf(datosXml.get("id_moneda"));
        String totalFormateado = !moneda.equals("XXX") ? "$ " + Utilities.formatoPesos.format(total) + " " + moneda : "-";
        datosXml.put(DATOSCFDIXML_TOTAL, totalFormateado);
        datosXml.remove("id_moneda");
        return datosXml;
    }

    /**
     * Metodo que añade los id de los xml cancelados a una lista global, para que si el
     * usuario cambia el estatus a cancelado, muestre los cancelados de la DB y los que
     * cancelo durante esa sesion.
     * @param idXMLCambiarEstatus
     *         * 0=Cancelado
     *         * 1=Vigente
     *         * 2=Descartado
     *         * 3=Verificado
     *         * 4=Descartado y Cancelado
     * @return estatus
     */
    @Override
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer estatus) {
        if (idXMLCambiarEstatus == null || estatus == null) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO,  KEY_MENSAJE, MENSAJE_VACIO);
        }
        if (!datosCFDIXMLRepository.existsById(idXMLCambiarEstatus)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, MENSAJE_SNCOINCIDENCIAS);
        }
        if (estatus>4 || estatus<0) {
            return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, MENSAJE_SNFORMATO);
        }
        int estatusAnterior = 1;
        if (cacheTemporalRedis.contieneIdEnEstatus(idXMLCambiarEstatus, 0)){
            estatusAnterior = 0;
        } else if (cacheTemporalRedis.contieneIdEnEstatus(idXMLCambiarEstatus, 2)){
            estatusAnterior = 2;
        } else if (cacheTemporalRedis.contieneIdEnEstatus(idXMLCambiarEstatus, 3)) {
            estatusAnterior = 3;
        } else if (cacheTemporalRedis.contieneIdEnEstatus(idXMLCambiarEstatus, 4)) {
            estatusAnterior = 4;
        } else {
            cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, null, estatus);
        }
        System.out.println("agregando " + idXMLCambiarEstatus + " de " + estatusAnterior + " a " + estatus );
        cacheTemporalRedis.moverEstatus(idXMLCambiarEstatus, estatusAnterior, estatus);

        logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
    }



    public Page<Map<String, Object>> adherirXmlTemporales(Page<Map<String, Object>> pageOriginal, int estadoFiltro) {

        List<Map<String, Object>> listOriginal = pageOriginal.getContent();
        Map<Long, Integer> mapaEstatusTemporales = new HashMap<>();
        cacheTemporalRedis.obtenerIdsPorEstatus(0).forEach(id -> mapaEstatusTemporales.put(id, 0)); // Cancelado
        cacheTemporalRedis.obtenerIdsPorEstatus(1).forEach(id -> mapaEstatusTemporales.put(id, 1)); // Vigente
        cacheTemporalRedis.obtenerIdsPorEstatus(2).forEach(id -> mapaEstatusTemporales.put(id, 2)); // Descartado
        cacheTemporalRedis.obtenerIdsPorEstatus(3).forEach(id -> mapaEstatusTemporales.put(id, 3)); // Verificado
        cacheTemporalRedis.obtenerIdsPorEstatus(4).forEach(id -> mapaEstatusTemporales.put(id, 4)); // Descartado y Cancelado
        logger.log(Level.INFO, "Mapa de estatus temporales COMPLETO: {0}", mapaEstatusTemporales);
        if (mapaEstatusTemporales.isEmpty()) {
            return pageOriginal;
        }
        List<Map<String, Object>> listaConsolidada = new ArrayList<>();
        Set<Long> idsYaEnPagina = new HashSet<>();

        for (Map<String, Object> filaOriginal : listOriginal) {
            Map<String, Object> filaModificable = new HashMap<>(filaOriginal);
            Long idDeFila = ((Number) filaModificable.get("id_detalle_xml")).longValue();
            Integer estatusTemporal = mapaEstatusTemporales.get(idDeFila);
            if (estatusTemporal != null) {
                filaModificable.put("estatus", estatusTemporal);
            }
            listaConsolidada.add(filaModificable);
            idsYaEnPagina.add(idDeFila);
        }
        List<Long> idsPorAdherir = new ArrayList<>();
        for (Long idTemporal : mapaEstatusTemporales.keySet()) {
            if (!idsYaEnPagina.contains(idTemporal)) {
                idsPorAdherir.add(idTemporal);
            }
        }
        if (!idsPorAdherir.isEmpty()) {
            logger.log(Level.INFO, "Adhiriendo {0} IDs de Redis que no estaban en la página", idsPorAdherir.size());

            List<Map<String, Object>> filasPorAdherir = detallesXMLRepository.obtenerDetalleDeVariosXML(idsPorAdherir);

            for (Map<String, Object> filaNueva : filasPorAdherir) {
                Map<String, Object> filaNuevaModificable = new HashMap<>(filaNueva);
                Long idNuevo = ((Number) filaNuevaModificable.get("id_detalle_xml")).longValue();
                Integer estatusTemp = mapaEstatusTemporales.get(idNuevo);

                if (estatusTemp != null) {
                    filaNuevaModificable.put("estatus", estatusTemp);
                }
                listaConsolidada.add(filaNuevaModificable);
            }
        }

        List<Map<String, Object>> listaFiltradaFinal;
        if (estadoFiltro == 3) {
            listaFiltradaFinal = listaConsolidada;
        } else {
            Set<Integer> estatusPermitidos = new HashSet<>();
            if (estadoFiltro == 0) {
                estatusPermitidos.addAll(Set.of(0, 2, 4));
            } else if (estadoFiltro == 1) {
                estatusPermitidos.addAll(Set.of(1, 3));
            }

            listaFiltradaFinal = listaConsolidada.stream()
                    .filter(fila -> {
                        Object estatusObj = fila.get("estatus");
                        if (estatusObj == null) return false;

                        Integer estatusFinal = ((Number) estatusObj).intValue();
                        return estatusPermitidos.contains(estatusFinal);
                    })
                    .toList();
        }
        return new PageImpl<>(
                listaFiltradaFinal,
                pageOriginal.getPageable(),
                listaFiltradaFinal.size()
        );
    }











//    /**
//     * Metodo opcional de obtenerDetallesXml
//     * @param pageOriginal el listado completo de los detalles guardados en la DB
//     * @return page con todos los xml incluidos los estatus
//     */
//    public Page<Map<String, Object>> adherirXmlTemporales(Page<Map<String, Object>> pageOriginal, int estado){
//        List<Map<String, Object>> listOriginal = pageOriginal.getContent();
//        List<Map<String, Object>> listModificada = new ArrayList<>();
//        Map<Long, Integer> mapaEstatusTemporales = new HashMap<>();
//        if (estado == 0 || estado == 3) {
//            cacheTemporalRedis.obtenerIdsPorEstatus(0).forEach(id -> mapaEstatusTemporales.put(id, 0)); // Cancelado
//            cacheTemporalRedis.obtenerIdsPorEstatus(2).forEach(id -> mapaEstatusTemporales.put(id, 2)); // Descartado
//            logger.log(Level.INFO, "Xml cancelados temporalmente: {0}", cacheTemporalRedis.obtenerIdsPorEstatus(0));
//            logger.log(Level.INFO, "Xml descartados temporalmente: {0}", cacheTemporalRedis.obtenerIdsPorEstatus(2));
//        }
//        if (estado == 1 || estado == 3) {
//            cacheTemporalRedis.obtenerIdsPorEstatus(1).forEach(id -> mapaEstatusTemporales.put(id, 1)); // Vigente
//            logger.log(Level.INFO, "Xml vigentes temporalmente: {0}", cacheTemporalRedis.obtenerIdsPorEstatus(1));
//
//        }
//        if (estado == 3){
//            cacheTemporalRedis.obtenerIdsPorEstatus(3).forEach(id -> mapaEstatusTemporales.put(id, 3)); // Verificado
//            cacheTemporalRedis.obtenerIdsPorEstatus(4).forEach(id -> mapaEstatusTemporales.put(id, 4)); // Descartado y Cancelado
//            logger.log(Level.INFO, "Xml verificados temporalmente: {0}", cacheTemporalRedis.obtenerIdsPorEstatus(3));
//            logger.log(Level.INFO, "Xml descartados y cancelados temporalmente: {0}", cacheTemporalRedis.obtenerIdsPorEstatus(4));
//        }
//        logger.log(Level.INFO, "Contenido FINAL del mapa de estatus temporales: {0}", mapaEstatusTemporales);
//
//        for (Map<String, Object> filaOriginal : listOriginal) {
//            Map<String, Object> filaModificable = new HashMap<>(filaOriginal);
//            Long idDeFila = ((Number) filaOriginal.get("idDetalleXml")).longValue();
//            Integer estatusTemporal = mapaEstatusTemporales.get(idDeFila);
//            if (estatusTemporal != null) {
//                filaModificable.put("estatus", estatusTemporal);
//            }
//            listModificada.add(filaModificable);
//        }
//        return new PageImpl<>(listModificada, pageOriginal.getPageable(), pageOriginal.getTotalElements());
//    }
}