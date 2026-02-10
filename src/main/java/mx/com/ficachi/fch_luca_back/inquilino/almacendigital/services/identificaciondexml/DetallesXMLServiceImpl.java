package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs.CentroCostoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.ClavesProductosServiciosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.ExportacionDetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class DetallesXMLServiceImpl implements DetallesXMLService {

    private final DetallesXMLRepository detallesXMLRepository;
    private final ExportacionDetallesXMLRepository exportacionDetallesXMLRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final CentroDeCostoRepository centroDeCostoRepository;
    private final ClavesProductosServiciosRepository clavesProductosServiciosRepository;
    private final ArchivoRepository archivoRepository;
    private final DetallesXMLServiceImpl detallesXMLServiceImplProxy;
    private final CacheTemporalRedis cacheTemporalRedis;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;


    Logger logger = Logger.getLogger(DetallesXMLServiceImpl.class.getName());

    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository,
                                  ExportacionDetallesXMLRepository exportacionDetallesXMLRepository,
                                  DatosCFDIXMLRepository datosCFDIXMLRepository,
                                  ClavesProductosServiciosRepository clavesProductosServiciosRepository,
                                  ArchivoRepository archivoRepository, CacheTemporalRedis cacheTemporalRedis,
                                  CentroDeCostoRepository centroDeCostoRepository,
                                  RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.exportacionDetallesXMLRepository = exportacionDetallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.clavesProductosServiciosRepository = clavesProductosServiciosRepository;
        this.archivoRepository = archivoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.centroDeCostoRepository = centroDeCostoRepository;
        this.objectMapper = objectMapper;
        this.detallesXMLServiceImplProxy = this;
        this.redisTemplate = redisTemplate;

    }
    String textoformaPago = "formaPago";
    String seriefolioStr = "serieFolio";
    String constidDetalleXML = "idDetalleXML";
    String constnombre = "nombre";
    private static final String USER_CACHE_PREFIX = "user_cache:";


    /**
     * Metodo que procesa los filtros para la búsqueda de detalles de xml para que se pueda hacer la consulta a la base de datos
     *
     * @param filtros el map con los filtros los cuales se deben validar
     * @return la lista de detalles de xml
     */
    public Page<Map<String, Object>> obtenerDetallesXML(String filtros, HttpServletRequest request) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {});
        int page = filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;
        Pageable pageable = PageRequest.of(page, 30);
        String ejercicio = (String) filtrosMap.get("ejercicio");
        String periodo = (String) filtrosMap.get("periodo");
        String diaEmision = (String) filtrosMap.get("emision");
        String diaTimbrado = (String) filtrosMap.get("timbrado");
        String fechaEmision;
        String fechaTimbrado;
        boolean esEmision = diaEmision != null;
        String serie = null;
        String folio = null;
        Map<String, String> mapBusquedaAmbigua = esBusquedaAmbigua(filtrosMap, serie, folio);
        String busquedaAmbigua = mapBusquedaAmbigua.get("busquedaAmbigua");
        serie =  mapBusquedaAmbigua.get("serie");
        folio =  mapBusquedaAmbigua.get("folio");

        /* Lista estatus:
        0 = cancelado
        3 = verificados
        5 = Todos los estatus */
        Integer estatus = (Integer) filtrosMap.getOrDefault(KEY_ESTATUS, 5);
        if (estatus == 5 ){
            estatus = null;
        }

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

        String cacheKey = getCacheNavegacionKey();
        List<Map<String, Object>> listaCompletaRedis;



        if (page == 0) {
            logger.log(Level.INFO, "Página 0 detectada. Regenerando caché de navegación: {0}", cacheKey);
            listaCompletaRedis = calcularListaCompletaRedis(filtrosMap, fechaEmision, fechaTimbrado,  estatus, serie, folio, busquedaAmbigua);

            String json = objectMapper.writeValueAsString(listaCompletaRedis);
            String email = TenantContext.getCurrentUser();
            String uuid = SessionService.getCookieValue(request, CADENA_UUID);
            String tknFusion = "user_session:" + email + uuid + ":fusion";
            Long ttlTknFusion = Objects.requireNonNull(redisTemplate.getExpire(tknFusion, TimeUnit.SECONDS));
            if (ttlTknFusion < 1199) {
                redisTemplate.expire(tknFusion, 1500, TimeUnit.SECONDS);
            }
            redisTemplate.opsForValue().set(cacheKey, json, ttlTknFusion, TimeUnit.SECONDS);
            logger.log(Level.INFO, "Caché guardado. {0} IDs en total.", listaCompletaRedis.size());
        } else {

            String json = (String) redisTemplate.opsForValue().get(cacheKey);
            listaCompletaRedis = objectMapper.readValue(json, new TypeReference<>() {}); //

            if (listaCompletaRedis == null) {
                logger.log(Level.WARNING, "Caché {0} no encontrado para página {1}. Recalculando...", new Object[]{cacheKey, page});
                throw new IllegalStateException("Tu sesión de filtros ha expirado. Por favor, reinicia la búsqueda.");
            }
        }

        boolean hayCambiosCC = cacheTemporalRedis.existenCambiosCentroCostos();
        if (hayCambiosCC) {
            cambiarCentrosCostos(listaCompletaRedis);
        }
        return paginarListaEnMemoria(listaCompletaRedis, pageable);
    }

    public interface ProductoProyeccion {
        Long getIdDetalle();      // ID del Producto
        Long getIdDato();         // ID de la Factura Padre
        Long getIdCentroCosto();  // ID del CC actual en BD
    }


    private void cambiarCentrosCostos(List<Map<String, Object>> listaOriginalDB) {

        try {
            Map<Long, Long> cambiosRedis = cacheTemporalRedis.obtenerMapCentrosCostosRedis();

            List<Long> idsFacturas = new ArrayList<>();
            for (Map<String, Object> fila : listaOriginalDB) {
                Object idObj = fila.get("idDatoCfdiXml"); // ID de la Factura
                if (idObj != null) idsFacturas.add(((Number) idObj).longValue());
            }
            List<ProductoProyeccion> todosLosProductos = detallesXMLRepository.findDatosCentroCosto(idsFacturas);

            if (todosLosProductos == null) {
                todosLosProductos = Collections.emptyList();
            }


            Map<Long, List<ProductoProyeccion>> productosPorFactura = todosLosProductos.stream()
                    .filter(Objects::nonNull)
                    .filter(prod -> prod.getIdDato() != null)
                    .collect(Collectors.groupingBy(ProductoProyeccion::getIdDato));

            Map<Long, Long> resultadoCalculado = new HashMap<>();
            final Long ID_VARIOS = -1L;


            productosPorFactura.forEach((idFactura, listaProductos) -> {
                Set<Long> ccsEncontrados = new HashSet<>();

                for (ProductoProyeccion prod : listaProductos) {
                    Long idDetalle = prod.getIdDetalle();

                    Long ccReal = null;
                    if (cambiosRedis != null && cambiosRedis.containsKey(idDetalle)) {
                        ccReal = cambiosRedis.get(idDetalle);
                    } else {
                        ccReal = prod.getIdCentroCosto();
                    }
                    if (ccReal != null) {
                        ccsEncontrados.add(ccReal);
                    } else {
                        ccsEncontrados.add(0L);
                    }
                }

                if (ccsEncontrados.isEmpty() || (ccsEncontrados.size() == 1 && ccsEncontrados.contains(0L))) {
                    resultadoCalculado.put(idFactura, null);
                } else if (ccsEncontrados.size() == 1) {
                    resultadoCalculado.put(idFactura, ccsEncontrados.iterator().next());
                } else {
                    resultadoCalculado.put(idFactura, ID_VARIOS);
                }
            });


            for (Map<String, Object> filaFactura : listaOriginalDB) {
                Long idFactura = ((Number) filaFactura.get("idDatoCfdiXml")).longValue();
                if (resultadoCalculado.containsKey(idFactura)) {
                    Long nuevoEstado = resultadoCalculado.get(idFactura);

                    if (ID_VARIOS.equals(nuevoEstado)) {
                        filaFactura.put("idCentroCosto", null);
                        filaFactura.put("centro_de_costo", "Varios");
                    } else {
                        filaFactura.put("idCentroCosto", nuevoEstado);
                        String nombreCC = detallesXMLRepository.findNombreCentroCosto(nuevoEstado);
                        filaFactura.put("centro_de_costo", (nuevoEstado == null) ? null : nombreCC);
                    }
                }
            }



        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al fusionar centros de costo de Redis", e);
        }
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
            Integer idDetalleXML = centroCosto.get(constidDetalleXML);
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
        int idDatosCFDI = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        Map<String, Object> cfdi = datosCFDIXMLRepository.obtenerCFDI(idDatosCFDI);
        List<Map<String, Object>> detallesXML = detallesXMLRepository.obtenerListaDetallesXML(idDatosCFDI);

        Map<String, Object> consulta = new HashMap<>();
        consulta.put("fecha", cfdi.get("fecha_emision"));
        consulta.put("emisorRfc", cfdi.get("razon_social") + "-" + cfdi.get("RFC_emisor"));
        consulta.put("uso", cfdi.get("id_catalogo_uso_cfdi"));
        consulta.put("tipo", cfdi.get("tipo_comprobante"));
        consulta.put("metodoPago", cfdi.get("metodo_pago"));
        consulta.put(textoformaPago, cfdi.get("id_forma_pago"));
        consulta.put(DATOSCFDIXML_TOTAL, cfdi.get(DATOSCFDIXML_TOTAL));
        consulta.put("centroCosto", cfdi.get("id_centro_de_costo"));

        List<Map<String, Object>> productos = new ArrayList<>();
        for (int i = 0; i < detallesXML.size(); i++) {
            Map<String, Object> detalle = new HashMap<>(detallesXML.get(i));
            if (filtro != null &&
                    !detalle.get(DETALLESXML_PRODUCTO).toString().toLowerCase().contains(filtro.toLowerCase())) {
                continue; // No coincide, lo ignoro
            }
            Map<String, Object> producto = new HashMap<>();
            BigDecimal precioUnitario = new BigDecimal(String.valueOf(detalle.get("precio_unitario")));
            BigDecimal total = new BigDecimal(String.valueOf(detalle.get(DATOSCFDIXML_TOTAL)));
            String claveDescripcion = clavesProductosServiciosRepository.obtenerClaveDescripcion(detalle
                    .get("id_clave_producto_servicio").toString());

            producto.put(constidDetalleXML, detalle.get("id_detalle_xml"));
            producto.put(DETALLESXML_PRODUCTO, detalle.get(DETALLESXML_PRODUCTO));
            producto.put("claveDescripcion", claveDescripcion);
            producto.put("cantidad", detalle.get("cantidad"));
            producto.put("precioU", precioUnitario);
            producto.put("totalProd", total);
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
    public Map<String, Object> obtenerDatosXML(Long idDetalleXML) {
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
     * Metodo que añade los id de las facturas a redis, para que si el
     * usuario cambia el estatus, muestre los xml de la DB y los que
     * que estan en redis durante esa sesion.
     * @param idXMLCambiarEstatus
     *         * -1=Verificar t o d o s
     *         * 0=Cancelado
     *         * 1=Vigente
     *         * 2=Descartado
     *         * 3=Verificado
     *         * 4=Descartado y Cancelado
     * @return estatus
     *
     */
    @Override
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer nuevoEstatus, String periodo, HttpServletRequest request) {

        try {
            if (idXMLCambiarEstatus == null) {
                return cambiarEstatusTodos(nuevoEstatus, periodo, request);
            }
            procesarCambioDeEstatusPorFactura(idXMLCambiarEstatus, nuevoEstatus, request);


            logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());

        }
    }
    private void procesarCambioDeEstatusPorFactura(Long idFactura, Integer nuevoEstatus, HttpServletRequest request) {

        Integer estatusAnterior = obtenerEstatusAnterior(idFactura); // 0, 1, 2, 3, 4 o null

        if (estatusAnterior != null) {
            cacheTemporalRedis.moverEstatus(idFactura, estatusAnterior, nuevoEstatus, request);
        } else {
            cacheTemporalRedis.moverEstatus(idFactura, null, nuevoEstatus, request);
        }
    }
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
     * Metodo auxiliar que verifica todos los xml en la db y en redis con estatus 1
     * @return estatus
     */
    private Map<String, Object> cambiarEstatusTodos(Integer nuevoEstatus, String periodo, HttpServletRequest request) {
        try {
            List<Long> ids = datosCFDIXMLRepository.obtenerIdsXMLVigentes(periodo);

            ids.forEach(id -> {
                Integer estatusActual = obtenerEstatusAnterior(id);
                cacheTemporalRedis.moverEstatus(id, estatusActual, nuevoEstatus, request);
            });
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
        logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Todas las facturas han cambiado a estatus " +  nuevoEstatus);
    }

    /**
     * Metodo que modifica el campo id_centro de costos de la DB
     * @param idDetalleXML la lista de ids que se van a actualizar
     * @param idCentroCostos el id del centro de costo que se le asignara a los ids
     * @return mapas de estado
     */
    @Transactional
    @Override
    public Map<String, Object> asignarCentroCostos(Long idDetalleXML, Long idCentroCostos, boolean asignarTodos, boolean esDato, boolean confirmar) {
        if (idDetalleXML == null ||  idDetalleXML == 0) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO,  KEY_MENSAJE, "Algun campo esta vacio");
        }
        if (idCentroCostos!=null &&!centroDeCostoRepository.existsById(idCentroCostos)) {
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, KEY_MENSAJE, "No existe ese centro de costo");
        }
        try {

            List<Long> idsAfectados = new ArrayList<>();

            if (esDato) {
                idsAfectados = datosCFDIXMLRepository.obtenerIdsDetalles(idDetalleXML);

            } else if (asignarTodos) {
                Long idDatoPadre = detallesXMLRepository.getIdDatoCfdiXml(idDetalleXML);
                idsAfectados = datosCFDIXMLRepository.obtenerIdsDetalles(idDatoPadre);

            } else {
                idsAfectados.add(idDetalleXML);
            }

            List<CentroCostoDTO> listaCambios = new ArrayList<>();

            Long valorCentroCosto = (idCentroCostos != null && idCentroCostos > 0) ? idCentroCostos : null;

            for (Long idDetalle : idsAfectados) {
                listaCambios.add(new CentroCostoDTO(idDetalle, valorCentroCosto));
            }

            if (!listaCambios.isEmpty()) {
                cacheTemporalRedis.guardarCentrosCosto(listaCambios);
                logger.log(Level.INFO, "Se adhirieron {0} cambios de CC en Redis", listaCambios.size());
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
    }



    public Map<String, Object> verificarExistenciaCentroCostos(Long id, Boolean esFactura, Long idCentroCostoNuevo) {
        try {
            if (esFactura == null || id == null || id == 0) {return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "Algún campo está vacío");}

            Map<Long, Long> cambiosRedis = cacheTemporalRedis.obtenerMapCentrosCostosRedis();

            if (esFactura) {
                List<ProductoProyeccion> productos = detallesXMLRepository.findDatosCentroCostoParaDetalleFactura(id);
                for (ProductoProyeccion prod : productos) {
                    Long idDetalle = prod.getIdDetalle();
                    Long ccActualEnDB = prod.getIdCentroCosto();
                    Long ccEfectivo;
                    if (cambiosRedis != null && cambiosRedis.containsKey(idDetalle)) {
                        ccEfectivo = cambiosRedis.get(idDetalle);
                    } else {
                        ccEfectivo = ccActualEnDB;
                    }
                    if (ccEfectivo != null && !ccEfectivo.equals(idCentroCostoNuevo)) {
                        return Map.of(KEY_ESTATUS, CODIGO_EXISTENTE, KEY_MENSAJE,
                                "La factura tiene al menos un producto con un centro de costo distinto asignado (posiblemente en cambios pendientes).");
                    }
                }
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Es posible asignar centro de costo");
            }
            else {
                Long ccEfectivo = detallesXMLRepository.findCentrosCostobyDetalle(id);
                if (cambiosRedis != null && cambiosRedis.containsKey(id)) {
                    ccEfectivo = cambiosRedis.get(id);
                }
                if (ccEfectivo != null && !ccEfectivo.equals(idCentroCostoNuevo)) {
                    return Map.of(KEY_ESTATUS, CODIGO_EXISTENTE, KEY_MENSAJE,
                            "El producto tiene un centro de costo distinto ya asignado.");
                }
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Es posible asignar centro de costo");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error verificando existencia CC", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
    }


    public Map<String, Object> getFacturaConProductoPaginado(Long idDatoXML, Integer pagina, String filtroProducto) {

        try {
            List<Map<String, Object>> productosDB = detallesXMLRepository.findProductos(idDatoXML, filtroProducto);
            int total = productosDB.size();
            int pageSize = 5;

            if (total == 0){
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, Map.of());
            }

            if (pagina == null || pagina < 0) pagina = 0;

            int from = pagina * pageSize;

            if (from >= total) {
                return Map.of(KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "Pagina fuera de rango");
            }
            int to = Math.min(from + pageSize, total);
            List<Map<String, Object>> productos = new ArrayList<>();
            for (Map<String, Object> fila : productosDB.subList(from, to)){
                productos.add(new HashMap<>(fila));
            }

            for (Map<String, Object> producto : productos) {
                Integer s = (Integer) producto.get(constidDetalleXML);
                Long idProducto = s.longValue();
                producto.put("detalleTotal", detallesXMLRepository.findProductoTotalDetalleById(idProducto));
                Map<String, Object> cc = new HashMap<>();
                if (cacheTemporalRedis.existenCambiosCentroCostos()){
                    Long idCentroCosto = obtenerCentroCostoDeRedis(idProducto);

                    if (idCentroCosto == null){
                      cc.put("id", null);
                      cc.put("nombre", null);
                    } else if (idCentroCosto == -1){
                        cc = detallesXMLRepository.findProductoCentroCostoDetalleById(idProducto);
                    } else {
                        cc.put("id", idCentroCosto);
                        cc.put("nombre", detallesXMLRepository.findNombreCentroCosto(idCentroCosto));
                    }
                } else {
                    cc = detallesXMLRepository.findProductoCentroCostoDetalleById(idProducto);
                }
                if (cc.get("id") != null && cc.get(constnombre) != null) {
                    producto.put("centroDeCostos", cc);
                } else {
                    producto.put("centroDeCostos", null);
                }
            }
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("totalElementos", total);
            respuesta.put("totalPaginas", (int) Math.ceil(total / 5.0));
            respuesta.put("paginaActual", pagina);
            respuesta.put("productos", productos);

            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, respuesta);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
    }



    public Long obtenerCentroCostoDeRedis(Long idProducto) {
        try {
            Map<Long, Long> cambiosRedis = cacheTemporalRedis.obtenerMapCentrosCostosRedis();

            if (cambiosRedis != null && cambiosRedis.containsKey(idProducto)) {
                return cambiosRedis.get(idProducto);
            }

        } catch (Exception e) {
            logger.severe("Error al leer Redis para producto individual: " + e.getMessage());
        }
        return -1L;
    }


    /**
     * Metodo para el carrusel, enviar los datos del detalle
     * @param idFacturaActual factura en la que esta
     * @param izquierda si es true
     * @param derecha
     * @return
     */
    @Override
    public Map<String, Object> getDetalleFacturaPaginado(Long idFacturaActual, boolean izquierda, boolean derecha) {
        if (idFacturaActual == null || idFacturaActual == 0) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO,  KEY_MENSAJE, "ID de factura vacío");
        }
        try{


            List<Long> listaFacturasMaestra = obtenerListaDeFacturasDesdeCache();
            logger.log(Level.INFO, "LISTA PROCESADA: {0}", listaFacturasMaestra);


            if (listaFacturasMaestra == null ) {
                return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, "Sesión expirada. Regresa a la lista.");
            }
            int indexActual = listaFacturasMaestra.indexOf(idFacturaActual);
            if (indexActual == -1) {
                return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "Esta factura ya no coincide con tus filtros.");
            }

            Long idFacturaAMostrar = idFacturaActual;

            if (izquierda) {
                if (indexActual > 0) {
                    idFacturaAMostrar = listaFacturasMaestra.get(indexActual - 1);
                }
                if (indexActual == 0) {

                    idFacturaAMostrar = listaFacturasMaestra.get(listaFacturasMaestra.size() - 1);
                }
            } else if (derecha){
                if (indexActual < (listaFacturasMaestra.size() - 1)) {
                    idFacturaAMostrar = listaFacturasMaestra.get(indexActual + 1);
                }
                if (indexActual == (listaFacturasMaestra.size() - 1)) {
                    idFacturaAMostrar = listaFacturasMaestra.get(0);
                }
            }

            Map<String, Object> facturaDB = datosCFDIXMLRepository.findFacturabyId(idFacturaAMostrar);
            Map<String, Object> factura = new HashMap<>(facturaDB);

            Long idPrimerProducto = datosCFDIXMLRepository.findFirstProducto(idFacturaAMostrar);
            factura.put("detalleTotal", datosCFDIXMLRepository.facturaTotalDetalleById(idFacturaAMostrar));

            if (cacheTemporalRedis.existenCambiosCentroCostos()){
                Map<String, Object> datosCentroCostoRedis =  new HashMap<>();
                String nombreCentroCosto = "";

                Long idCentroCosto = obtenerCentroCostoResumido(idFacturaAMostrar);
                if (idCentroCosto == null){
                    nombreCentroCosto = null;
                } else {
                    if (idCentroCosto > 0) {
                        nombreCentroCosto = detallesXMLRepository.findNombreCentroCosto(idCentroCosto);
                    }
                    if (idCentroCosto == -1){
                        idCentroCosto = null;
                        nombreCentroCosto = "Varios";
                    }
                }
                datosCentroCostoRedis.put("centro_de_costo", nombreCentroCosto);
                datosCentroCostoRedis.put("id_centro_de_costo", idCentroCosto);
                factura.put("centroCosto", datosCentroCostoRedis);

            } else {
                factura.put("centroCosto", datosCFDIXMLRepository.findCentroCostoFactura(idPrimerProducto));
            }


            return Map.of(KEY_ESTATUS, CODIGO_EXITO,  KEY_RESULTADO, factura);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en navegación");
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  "Error en navegacion");
        }
    }

    public Long obtenerCentroCostoResumido(Long idFactura) {
        try {
            Map<Long, Long> cambiosRedis = cacheTemporalRedis.obtenerMapCentrosCostosRedis();

            List<ProductoProyeccion> productos = detallesXMLRepository.findDatosCentroCostoParaDetalleFactura(idFactura);

            if (productos.isEmpty()) return null;

            Set<Long> ccsEncontrados = new HashSet<>();
            final Long ID_VARIOS = -1L;

            for (ProductoProyeccion prod : productos) {
                Long idDetalle = prod.getIdDetalle();
                Long ccFinal;
                if (cambiosRedis.containsKey(idDetalle)) {
                    ccFinal = cambiosRedis.get(idDetalle);
                } else {
                    ccFinal = prod.getIdCentroCosto();
                }
                if (ccFinal != null) {
                    ccsEncontrados.add(ccFinal);
                } else {
                    ccsEncontrados.add(0L);
                }
            }
            if (ccsEncontrados.size() > 1) {
                return ID_VARIOS;
            }
            Long unicoId = ccsEncontrados.iterator().next();
            return (unicoId == 0L) ? null : unicoId;
        } catch (Exception e) {
            logger.severe("Error calculando CC resumen: " + e.getMessage());
            return null;
        }
    }


    /**
     *  Trae los ids de las facturas mostradas en orden
     * @return lista de ids
     */
    private List<Long> obtenerListaDeFacturasDesdeCache() {
        try {
            List<Map<String, Object>> listaCopiadaDeRedis = obtenerListaDesdeCache();

            if (listaCopiadaDeRedis == null || listaCopiadaDeRedis.isEmpty()) {
                return Collections.emptyList();
            }
            Set<Long> idsDeFacturaUnicos = new LinkedHashSet<>();

            for (Map<String, Object> fila : listaCopiadaDeRedis) {
                Object idObj = fila.get("idDatoCfdiXml");

                if (idObj instanceof Number num) {
                    idsDeFacturaUnicos.add(num.longValue());
                }
            }
            return new ArrayList<>(idsDeFacturaUnicos);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al deserializar caché para navegación", e);
            return List.of();
        }
    }


    /**
     * Trae la llave para acceder a REDIS
     */
    private String getCacheNavegacionKey() {
        String correo = TenantContext.getCurrentUser();
        String rfcUsuario = TenantContext.getCurrentTenant();
        if (rfcUsuario == null || rfcUsuario.isEmpty()) {
            throw new IllegalStateException("No se pudo encontrar el RFC del usuario en el TenantContext");
        }
        if (correo == null || correo.isEmpty()) {
            throw new IllegalStateException("No se pudo encontrar el correo del usuario en el TenantContext");
        }
        return USER_CACHE_PREFIX + correo + ":listaFacturas:" + rfcUsuario;
    }

    private List<Map<String, Object>> calcularListaCompletaRedis(Map<String, Object> filtrosMap,
                                                                 String fechaEmision, String fechaTimbrado,
                                                                 Integer estatus, String serie, String folio, String busquedaAmbigua) {
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo = (String) filtrosMap.get("metodo");
        String formaPago = (String) filtrosMap.get("forma");
        String producto = (String) filtrosMap.get(constnombre);
        Integer centro = (Integer) filtrosMap.get("centro");
        boolean filtrarNulos = false;
        Integer forma = null;
        if (formaPago != null){
            forma = Integer.parseInt(formaPago);
        }

        List<Map<String, Object>> listaCompleta = datosCFDIXMLRepository.obtenerFacturasSinPaginacion(fechaEmision, fechaTimbrado, busquedaAmbigua, emisor, uso,
                tipo, metodo, forma, producto, centro, estatus, filtrarNulos, serie, folio);

        List<Map<String, Object>> listaLimpia = convertirAListaModificable(listaCompleta);

        return fusionarConRedis(listaLimpia,  filtrosMap, fechaEmision, fechaTimbrado, serie, folio, estatus);
    }



    /**
     * Orquestador principal: Toma la lista de la BD, la fusiona con Redis
     * y la filtra para devolver la "copia fiel" que verá el front-end.
     */
    private List<Map<String, Object>> fusionarConRedis(List<Map<String, Object>> listOriginalDB, Map<String, Object> filtrosMap,
                                                       String fechaEmision, String fechaTimbrado, String serie, String folio, Integer estatus) {

        Map<Long, Integer> mapaEstatusTemporales = cargarMapaEstatusTemporales();

        if (mapaEstatusTemporales.isEmpty()) {
            return new ArrayList<>(listOriginalDB);
        }

        Set<Long> idsYaProcesados = new HashSet<>();
        List<Map<String, Object>> listaEnriquecida = enriquecerLista(listOriginalDB, mapaEstatusTemporales, idsYaProcesados);

        List<Map<String, Object>> filasAdheridas = adherirFilasFaltantes(mapaEstatusTemporales, idsYaProcesados, filtrosMap, fechaEmision, fechaTimbrado, serie, folio);

        List<Map<String, Object>> listaConsolidada = new ArrayList<>(listaEnriquecida);
        listaConsolidada.addAll(filasAdheridas);

        List<Map<String, Object>> listaFinal = filtrarListaFinal(listaConsolidada, estatus);


        return listaFinal;

    }


    /**
     * 1. Carga TODOS los estatus temporales de Redis en un mapa.
     */
    private Map<Long, Integer> cargarMapaEstatusTemporales() {
        Map<Long, Integer> mapaEstatusTemporales = new HashMap<>();
        cacheTemporalRedis.obtenerIdsPorEstatus(0).forEach(id -> mapaEstatusTemporales.put(id, 0)); // Cancelado
        cacheTemporalRedis.obtenerIdsPorEstatus(1).forEach(id -> mapaEstatusTemporales.put(id, 1)); // Vigente
        cacheTemporalRedis.obtenerIdsPorEstatus(2).forEach(id -> mapaEstatusTemporales.put(id, 2)); // Descartado
        cacheTemporalRedis.obtenerIdsPorEstatus(3).forEach(id -> mapaEstatusTemporales.put(id, 3)); // Verificado
        cacheTemporalRedis.obtenerIdsPorEstatus(4).forEach(id -> mapaEstatusTemporales.put(id, 4)); // Descartado y Cancelado
        logger.log(Level.INFO, "Mapa de estatus temporales COMPLETO: {0}", mapaEstatusTemporales);
        return mapaEstatusTemporales;
    }

    /**
     * 2. ENRIQUECER: Itera la lista de la BD, crea copias modificables y
     * actualiza el 'estatus' si existe en el mapa de Redis.
     * También registra los IDs que ya procesó.
     */
    private List<Map<String, Object>> enriquecerLista(List<Map<String, Object>> listOriginalDB,
                                                      Map<Long, Integer> mapaEstatusTemporales,
                                                      Set<Long> idsYaProcesados) {

        List<Map<String, Object>> listaEnriquecida = new ArrayList<>();
        for (Map<String, Object> filaOriginal : listOriginalDB) {
            Map<String, Object> filaModificable = new HashMap<>(filaOriginal);
            Object idObj = filaModificable.get("idDatoCfdiXml");
            if (idObj == null) {
                listaEnriquecida.add(filaModificable);
                continue;
            }
            Long idDeFila = ((Number) idObj).longValue();
            Integer estatusTemporal = mapaEstatusTemporales.get(idDeFila);

            if (estatusTemporal != null) {
                filaModificable.put(KEY_ESTATUS, estatusTemporal);
            }
            listaEnriquecida.add(filaModificable);
            idsYaProcesados.add(idDeFila);
        }
        return listaEnriquecida;
    }


    /**
     * 3. ADHERIR: Encuentra IDs en Redis que no estaban en la lista de la BD,
     * los busca en la BD (aplicando los filtros) y los enriquece.
     */
    private  List<Map<String, Object>> adherirFilasFaltantes(Map<Long, Integer> mapaEstatusTemporales, Set<Long> idsYaProcesados,
                                                             Map<String, Object> filtrosMap, String fechaEmision, String fechaTimbrado, String serie, String folio) {

        List<Map<String, Object>> filasAdheridas = new ArrayList<>();
        List<Long> idsPorAdherir = new ArrayList<>();

        for (Long idTemporal : mapaEstatusTemporales.keySet()) {
            if (!idsYaProcesados.contains(idTemporal)) {
                idsPorAdherir.add(idTemporal);
            }
        }
        if (idsPorAdherir.isEmpty()) {
            return filasAdheridas;
        }

        logger.log(Level.INFO, "Adhiriendo {0} IDs de Redis que coinciden con el filtro", idsPorAdherir.size());

        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo = (String) filtrosMap.get("metodo");
        String formaPago = (String) filtrosMap.get("forma");
        Integer forma = null;
        if (formaPago != null){
            forma = Integer.parseInt(formaPago);
        }
        String producto = (String) filtrosMap.get(constnombre);
        Integer centro = (Integer) filtrosMap.get("centro");
        boolean filtrarNulos = false;
        Integer estatus = null;
        Map<String, String> mapBusquedaAmbigua = esBusquedaAmbigua(filtrosMap, serie, folio);
        String busquedaAmbigua = mapBusquedaAmbigua.get("busquedaAmbigua");
        serie =  mapBusquedaAmbigua.get("serie");
        folio =  mapBusquedaAmbigua.get("folio");


        if (idsPorAdherir.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> filasEncontradas = datosCFDIXMLRepository.obtenerDatosCfdi(
                idsPorAdherir, fechaEmision, fechaTimbrado, busquedaAmbigua, emisor, uso,
                tipo, metodo, forma, producto, centro, estatus, filtrarNulos,
                Pageable.unpaged(), serie, folio);

        for (Map<String, Object> filaNueva : filasEncontradas) {
            Map<String, Object> filaNuevaModificable = new HashMap<>(filaNueva);
            Long idNuevo = ((Number) filaNuevaModificable.get("idDatoCfdiXml")).longValue();
            Integer estatusTemp = mapaEstatusTemporales.get(idNuevo);
            if (estatusTemp != null) {
                filaNuevaModificable.put(KEY_ESTATUS, estatusTemp);
            }
            filasAdheridas.add(filaNuevaModificable);
        }
        return filasAdheridas;
    }

    private Map<String, String> esBusquedaAmbigua(Map<String, Object> filtrosMap, String serie, String folio){
        String busquedaAmbigua = null;
        if (filtrosMap.containsKey(seriefolioStr) && filtrosMap.get(seriefolioStr) != null && filtrosMap.get(seriefolioStr) != "") {
            String serieFolioCompleto = filtrosMap.getOrDefault(seriefolioStr, null).toString();
            if (serieFolioCompleto.contains("-")){
                String[] seriefolio = serieFolioCompleto.split("-");
                serie = seriefolio.length > 0 ? seriefolio[0].trim() : "";
                folio = seriefolio.length > 1 ? seriefolio[1].trim() : "";
            }else {
                busquedaAmbigua = serieFolioCompleto;
            }
        }
        Map<String, String> mapBusquedaAmbigua = new HashMap<>();
        mapBusquedaAmbigua.put("busquedaAmbigua", busquedaAmbigua);
        mapBusquedaAmbigua.put("serie", serie);
        mapBusquedaAmbigua.put("folio", folio);

        return mapBusquedaAmbigua;
    }

    /**
     * 4. FILTRAR: Toma la lista consolidada y aplica el filtro final
     * basado en la lógica de negocio .
     */
    private List<Map<String, Object>> filtrarListaFinal(List<Map<String, Object>> listaConsolidada, Integer estado) {

        if (estado == null) {
            return listaConsolidada;
        }
        Set<Integer> estatusPermitidos = new HashSet<>();
        if (estado == 0) {
            estatusPermitidos.addAll(Set.of(0));
        }
        else if (estado == 3) {
            estatusPermitidos.addAll(Set.of(1,3));
        }
        return listaConsolidada.stream()
                .filter(fila -> {
                    Object estatusObj = fila.get(KEY_ESTATUS);
                    if (estatusObj == null) return false;
                    Integer estatusFinal = ((Number) estatusObj).intValue();
                    return estatusPermitidos.contains(estatusFinal);
                }).toList();
    }

    private Page<Map<String, Object>> paginarListaEnMemoria(List<Map<String, Object>> listaCompleta, Pageable pageable) {
        int total = listaCompleta.size();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), total);
        List<Map<String, Object>> subList;
        if (start >= total) {
            subList = Collections.emptyList();
        } else {
            subList = listaCompleta.subList(start, end);
        }
        return new PageImpl<>(subList, pageable, total);
    }

    /**
     * Helper para "limpiar" la lista de solo lectura que devuelve Spring Data JPA.
     * Convierte una List<TupleBackedMap> en una List<HashMap>.
     *
     * @param listaDeSoloLectura La lista de la base de datos.
     * @return Una nueva lista (ArrayList) que SÍ se puede guardar en Redis.
     */
    private List<Map<String, Object>> convertirAListaModificable(List<Map<String, Object>> listaDeSoloLectura) {
        if (listaDeSoloLectura == null) {
            return new ArrayList<>();
        }
        return listaDeSoloLectura.stream()
                .map(HashMap::new)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene el total de cfdis en la bd q corresponden al mes y año y cuantos de esos están verificados
     * @return json
     */
    @Override
    public Map<String, Object> obtenerEstadisticasCache() {
        try {
            List<Map<String, Object>> listaMaestraCompleta = obtenerListaDesdeCache();


            if (listaMaestraCompleta == null || listaMaestraCompleta.isEmpty()) {
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, Map.of("totalRegistros", 0, "totalVerificados", 0));
            }
            int totalRegistros = listaMaestraCompleta.size();
            AtomicBoolean tieneIncidencias = new AtomicBoolean(false);
            long totalVerificados = listaMaestraCompleta.stream()
                    .filter(fila -> {
                        Object estatusObj = fila.get(KEY_ESTATUS);
                        if (estatusObj == null) return false;
                        Integer estatusFinal = ((Number) estatusObj).intValue();
                        Object adverObj = fila.get(DATOSCFDIXML_ADVERTENCIA);
                        Integer adverFinal = ((Number) adverObj).intValue();
                        if (adverFinal != 0) tieneIncidencias.set(true);
                        return Integer.valueOf(3).equals(estatusFinal);
                    }).count();
            Map<String, Object> jsonStats = new HashMap<>();
            jsonStats.put("tieneIncidencias", tieneIncidencias);
            jsonStats.put("totalRegistros", totalRegistros);
            jsonStats.put("totalVerificados", totalVerificados);
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, jsonStats);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al deserializar caché para navegación", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
    }


    /**
     *  Trae la lista de redis
     * @return lista de redis
     */
    private List<Map<String, Object>> obtenerListaDesdeCache() {
        try {
            String cacheKey = getCacheNavegacionKey();

            String json = (String) redisTemplate.opsForValue().get(cacheKey);
            if (json == null) {
                return Collections.emptyList();
            }
            List<Map<String, Object>> listaRedis =  objectMapper.readValue(json, new TypeReference<>() {});

            if (listaRedis == null) {
                logger.log(Level.WARNING, "Caché no encontrado o vacío: {0}", cacheKey);
                return Collections.emptyList();
            }

            return listaRedis;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error crítico al leer/deserializar de Redis:", e);
            return Collections.emptyList();
        }
    }

    /**
     * Virifica todas las facturas que estan en la lista de redis
     * @return Mapa de estados
     */
    @Override
    public Map<String, Object> verificarFacturasMasivamente(List<Long> idsFacturas, HttpServletRequest request) {
        if (idsFacturas == null || idsFacturas.isEmpty()) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE, "No se seleccionaron facturas para verificar.");
        }
        final Integer ESTATUS_VERIFICADO = 3;
        try {
            for (Long idFactura : idsFacturas) {
                procesarCambioDeEstatusPorFactura(idFactura, ESTATUS_VERIFICADO, request);
            }
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "Facturas verificadas correctamente.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en verificación masiva", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
    }

    /**
     * Guarda lo de redis en la base de datos y borra el cache, menos la lista de facturas
     * @return mapa de estados
     */
    @Override
    public Map<String, Object> guardadoAutomatico() {
        Map<String, Object> respuesta = Map.of();
        try {
            respuesta = new HashMap<>(guardarCentrosCostoDB());
            guardarEstatusRedisADB();
            String email = TenantContext.getCurrentUser();
            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + ":estatusTemporal:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            if (!respuesta.containsKey(KEY_MENSAJE)) {
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
            }
            respuesta.put(KEY_MENSAJE, "Datos guardados");
            return respuesta;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al guardar", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
    }

    /**
     * Guarda lo de redis en la base de datos y borra el cache de redis
     * @return mapa de estado
     */
    @Override
    public Map<String, Object> finalizar() {
        Map<String, Object> respuesta = Map.of();
        try {
            respuesta = new HashMap<>(guardarCentrosCostoDB());
            guardarEstatusRedisADB();
            //borrar cache
            String email = TenantContext.getCurrentUser();
            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + ":estatusTemporal:*");
            redisTemplate.delete(USER_CACHE_PREFIX + email + ":listaFacturas:" + TenantContext.getCurrentTenant()); // aqui si se borra la lista de navegacion
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            if (!respuesta.containsKey(KEY_MENSAJE)) {
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
            }
            respuesta.put(KEY_MENSAJE, "Datos guardados");
            return respuesta;
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al guardar", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
    }

    /**
     * Borra lo del cache de redis sin guardar en la base de datos
     * @return
     */
    @Override
    public Map<String, Object> descartarCambios() {
        try {
            String email = TenantContext.getCurrentUser();
            redisTemplate.delete(USER_CACHE_PREFIX + email + ":listaFacturas:" + TenantContext.getCurrentTenant());
            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + ":estatusTemporal:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            cacheTemporalRedis.borrarListaCentrosCostosRedis();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al descartar", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }
        return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
    }


    /**
     * metodo helper
     */
    private void guardarEstatusRedisADB(){
        Map<Integer, List<Long>> mapaEstatus = new HashMap<>();
        List<Integer> estatusPosibles = List.of(0, 1, 2, 3, 4);
        for (Integer estatus : estatusPosibles) {
            List<Long> idsEnEstatus = cacheTemporalRedis.obtenerIdsPorEstatus(estatus);
            mapaEstatus.put(estatus, idsEnEstatus);
            datosCFDIXMLRepository.modificarVariosEstatus(mapaEstatus.get(estatus), estatus);
        }
        logger.log(Level.INFO, "Estatus guardados correctamente");
    }

    /**
     * Metodo helper
      * @return
     */
    @Transactional
    protected Map<String, Object> guardarCentrosCostoDB() {
        int cambiosAplicados = 0;
        try {
             List<CentroCostoDTO> listaRedis = cacheTemporalRedis.obtenerListaCentrosCostosRedis();
            if (listaRedis.isEmpty()) {
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, "La lista en redis estaba vacía.");
            }

            for (CentroCostoDTO cambio : listaRedis) {
                Long idDetalle = cambio.getIdDetalle();
                Long idCentroCosto = cambio.getIdCentroCosto(); // Puede ser null si se des asignó

                // Validación de existencia (Opcional, pero recomendada)
                if (idDetalle != null) {
                    // Llamamos a tu repositorio existente
                    detallesXMLRepository.actualizarCentroDeCostoDeUnId(idDetalle, idCentroCosto);
                    cambiosAplicados++;
                }
            }
            cacheTemporalRedis.borrarListaCentrosCostosRedis();

        }catch (Exception e) {
            logger.log(Level.SEVERE, String.format("Error al aplicar cambios de Redis: %s", e.getMessage()));
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, "Error al guardar: " + e.getMessage());
        }
        logger.log(Level.INFO, "Centros de costo guardados correctamente");
        return Map.of(
                KEY_ESTATUS, CODIGO_EXITO,
                KEY_MENSAJE, "Se aplicaron " + cambiosAplicados + " cambios correctamente."
        );
    }
}