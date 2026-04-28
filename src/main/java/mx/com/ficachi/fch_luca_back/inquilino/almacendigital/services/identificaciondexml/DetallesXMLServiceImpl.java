package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.DateFilterIdentificacionXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter.FiltroIdentificacionXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ConsultaChequesProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections.ProductosProjection;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.ClavesProductosServiciosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.identificaciondexml.ExportacionDetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.CacheTemporalRedis;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.DateFormatUtils;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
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
    private final CacheTemporalRedis cacheTemporalRedis;

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    Logger logger = Logger.getLogger(DetallesXMLServiceImpl.class.getName());

    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository,
                                  ExportacionDetallesXMLRepository exportacionDetallesXMLRepository,
                                  DatosCFDIXMLRepository datosCFDIXMLRepository,
                                  ClavesProductosServiciosRepository clavesProductosServiciosRepository,
                                  ArchivoRepository archivoRepository,
                                  CentroDeCostoRepository centroDeCostoRepository,
                                  CacheTemporalRedis cacheTemporalRedis,
                                  RedisTemplate<String, Object> redisTemplate,
                                  ObjectMapper objectMapper) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.exportacionDetallesXMLRepository = exportacionDetallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.clavesProductosServiciosRepository = clavesProductosServiciosRepository;
        this.centroDeCostoRepository = centroDeCostoRepository;
        this.archivoRepository = archivoRepository;
        this.cacheTemporalRedis = cacheTemporalRedis;
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;

    }

    private static final String USER_CACHE_PREFIX = "user_cache:";
    private static final String KEY_FORMA_PAGO = "formaPago";
    private static final String KEY_ID_DETALLE_XML = "idDetalleXML";
    private static final String KEY_ESTATUS_TEMPORAL = ":estatusTemporal:*";
    private static final String KEY_LISTA_FACTURAS= ":listaFacturas:";


    /**
     * Metodo que procesa los filtros para la búsqueda de detalles de xml para que se pueda hacer la consulta a la base de datos
     *
     * @param filtros el map con los filtros los cuales se deben validar
     * @return la lista de detalles de xml
     */
    @Override
    public Page<IdentificacionXMLConsulta> obtenerDetallesXML(String filtros, HttpServletRequest request) throws JsonProcessingException {

        FiltroIdentificacionXML filtrosDTO = objectMapper.readValue(filtros, FiltroIdentificacionXML.class);
        int page = filtrosDTO.getPage() != null ? filtrosDTO.getPage() : 0;
        Pageable pageable = PageRequest.of(page, 30);

        /* Lista de estatus:
        0 = cancelado
        3 = verificados
        5 = Todos los estatus */
        Integer estatus = filtrosDTO.getEstatus();
        estatus = estatus == 5 ? null : estatus;
        DateFilterIdentificacionXML dateFilter = armarDateFilter(filtrosDTO);

        String cacheKey = getCacheNavegacionKey();
        List<IdentificacionXMLConsulta> listaCompletaRedis;

        if (page == 0) {
            logger.log(Level.INFO, "Página 0 detectada. Regenerando caché de navegación: {0}", cacheKey);
            listaCompletaRedis = calcularListaCompletaRedis(filtrosDTO, dateFilter,  estatus);

            String json = objectMapper.writeValueAsString(listaCompletaRedis);
            String email = TenantContext.getCurrentUser();
            String uuid = SessionService.getCookieValue(request, CADENA_UUID);
            String tknTemporal = "user_session:" + email + uuid + ":temporal";
            Long ttlTknTemp = Objects.requireNonNull(redisTemplate.getExpire(tknTemporal, TimeUnit.SECONDS));
            if (ttlTknTemp > 0) {
                redisTemplate.expire(tknTemporal, ttlTknTemp, TimeUnit.SECONDS);

                String permisosKey = "user_session:" + email + uuid + ":permisos";
                redisTemplate.expire(permisosKey, ttlTknTemp, TimeUnit.SECONDS);
                redisTemplate.opsForValue().set(cacheKey, json, ttlTknTemp, TimeUnit.SECONDS);
            }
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

    @Override
    public Paginacion<IdentificacionXMLConsulta> obtenerDetallesXMLPaginado(String filtros, HttpServletRequest request) throws JsonProcessingException {

        FiltroIdentificacionXML filtrosDTO = objectMapper.readValue(filtros, FiltroIdentificacionXML.class);
        int page = filtrosDTO.getPage() != null ? filtrosDTO.getPage() : 0;
        Pageable pageable = PageRequest.of(page, 30);

        /* Lista de estatus:
        0 = cancelado
        3 = verificados
        5 = Todos los estatus */
        Integer estatus = filtrosDTO.getEstatus();
        estatus = estatus == 5 ? null : estatus;
        DateFilterIdentificacionXML dateFilter = armarDateFilter(filtrosDTO);

        String cacheKey = getCacheNavegacionKey();
        List<IdentificacionXMLConsulta> listaCompletaRedis;

//        boolean hayCambiosCC = cacheTemporalRedis.existenCambiosCentroCostos();
//        if (hayCambiosCC) {
//            cambiarCentrosCostos(listaCompletaRedis);
//        }
         // return paginarListaEnMemoria(listaCompletaRedis, pageable);


        return Paginacion.paginacion(listaPaginadaXML(filtrosDTO, dateFilter,  estatus, page));
    }

    private DateFilterIdentificacionXML armarDateFilter(FiltroIdentificacionXML filtrosDTO) {
        String fechaBase = filtrosDTO.getPeriodo() + "-" + filtrosDTO.getEjercicio();
        LocalDateTime emisionInicio = DateFormatUtils.stringALocalDateTimeMMYYYY(fechaBase);
        LocalDateTime emisionFin = emisionInicio.plusMonths(1);

        LocalDateTime timbradoInicio = null;
        LocalDateTime timbradoFin = null;

        if (filtrosDTO.getEmision() != null && !filtrosDTO.getEmision().isBlank()) {
            emisionInicio = DateFormatUtils.stringALocalDateTimeDDMMYYYY(filtrosDTO.getEmision() + "-" + fechaBase);
            emisionFin = emisionInicio.plusDays(1);
        }
        if (filtrosDTO.getTimbrado() != null && !filtrosDTO.getTimbrado().isBlank()) {
            timbradoInicio = DateFormatUtils.stringALocalDateTimeDDMMYYYY(filtrosDTO.getTimbrado() + "-" + fechaBase);
            timbradoFin = timbradoInicio.plusDays(1);
        }

        DateFilterIdentificacionXML dateFilterIdentificacionXML = new DateFilterIdentificacionXML();
        dateFilterIdentificacionXML.setEmisionInicio(emisionInicio);
        dateFilterIdentificacionXML.setEmisionFin(emisionFin);
        dateFilterIdentificacionXML.setTimbradoInicio(timbradoInicio);
        dateFilterIdentificacionXML.setTimbradoFin(timbradoFin);

        return dateFilterIdentificacionXML;
    }

    public interface ProductoProyeccion {
        Long getIdDetalle();      // Id del Producto
        Long getIdDato();         // Id de la Factura Padre
        Long getIdCentroCosto();  // Id del CC actual en BD
    }


    private void cambiarCentrosCostos(List<IdentificacionXMLConsulta> listaOriginalDB) {

        try {
            Map<Long, Long> cambiosRedis = cacheTemporalRedis.obtenerMapCentrosCostosRedis();

            List<Long> idsFacturas = listaOriginalDB.stream()
                    .map(IdentificacionXMLConsulta::getIdDatoCfdiXml)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            List<ProductoProyeccion> todosLosProductos = detallesXMLRepository.findDatosCentroCosto(idsFacturas);
            if (todosLosProductos == null) todosLosProductos = Collections.emptyList();

            Map<Long, List<ProductoProyeccion>> productosPorFactura = todosLosProductos.stream()
                    .filter(Objects::nonNull)
                    .filter(prod -> prod.getIdDato() != null)
                    .collect(Collectors.groupingBy(ProductoProyeccion::getIdDato));

            final Long idVarios = -1L;
            Map<Long, Long> resultadoCalculado = new HashMap<>();
            relacionProductoCC(productosPorFactura, cambiosRedis, resultadoCalculado, idVarios);

            Set<Long> idsCC = resultadoCalculado.values().stream()
                    .filter(Objects::nonNull)
                    .filter(id -> !id.equals(idVarios)) // excluye "Varios"
                    .collect(Collectors.toSet());

            Map<Long, String> nombresCC = cargarNombresCC(idsCC);
            for (IdentificacionXMLConsulta filaFactura : listaOriginalDB) {
                Long idFactura = filaFactura.getIdDatoCfdiXml();
                if (resultadoCalculado.containsKey(idFactura)) {
                    Long nuevoEstado = resultadoCalculado.get(idFactura);

                    if (idVarios.equals(nuevoEstado)) {
                        filaFactura.setIdCentroCosto(null);
                        filaFactura.setCentroDeCosto(CADENA_VARIOS);
                    } else if (nuevoEstado == null) {
                        filaFactura.setIdCentroCosto(null);
                        filaFactura.setCentroDeCosto(null);
                    } else {
                        filaFactura.setIdCentroCosto(nuevoEstado);
                        String nombreCC = nombresCC.get(nuevoEstado);
                        filaFactura.setCentroDeCosto(nombreCC);
                    }
                }
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al fusionar centros de costo de Redis", e);
        }
    }

    private void relacionProductoCC(Map<Long, List<ProductoProyeccion>> productosPorFactura,
                                    Map<Long, Long> cambiosRedis, Map<Long, Long> resultadoCalculado,
                                    Long idVarios){

        productosPorFactura.forEach((idFactura, listaProductos) -> {
            Set<Long> ccsEncontrados = new HashSet<>();

            for (ProductoProyeccion prod : listaProductos) {
                Long idDetalle = prod.getIdDetalle();
                Long ccReal = prod.getIdCentroCosto();
                if (cambiosRedis != null && cambiosRedis.containsKey(idDetalle)) {
                    ccReal = cambiosRedis.get(idDetalle);
                }
                ccsEncontrados.add(Objects.requireNonNullElse(ccReal, 0L));
            }

            if (ccsEncontrados.isEmpty() || (ccsEncontrados.size() == 1 && ccsEncontrados.contains(0L))) {
                resultadoCalculado.put(idFactura, null);
            } else if (ccsEncontrados.size() == 1) {
                resultadoCalculado.put(idFactura, ccsEncontrados.iterator().next());
            } else {
                resultadoCalculado.put(idFactura, idVarios);
            }
        });
    }

    private Map<Long, String> cargarNombresCC(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyMap();

        List<Map<String, Object>> rows = detallesXMLRepository.findNombresCentroCosto(new ArrayList<>(ids));
        Map<Long, String> map = new HashMap<>();
        for (Map<String, Object> r : rows) {
            Long id = ((Number) r.get("id")).longValue();
            String nombre = (String) r.get("nombre");
            map.put(id, nombre);
        }
        return map;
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
        consulta.put(KEY_FORMA_PAGO, cfdi.get("id_forma_pago"));
        consulta.put(DATOSCFDIXML_TOTAL, cfdi.get(DATOSCFDIXML_TOTAL));
        consulta.put(CENTRODECOSTO, cfdi.get(CENTRODECOSTO_ID));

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

            producto.put(KEY_ID_DETALLE_XML, detalle.get("id_detalle_xml"));
            producto.put(DETALLESXML_PRODUCTO, detalle.get(DETALLESXML_PRODUCTO));
            producto.put("claveDescripcion", claveDescripcion);
            producto.put("cantidad", detalle.get("cantidad"));
            producto.put("precioU", precioUnitario);
            producto.put("totalProd", total);
            producto.put("descuento", detalle.get("descuento"));
            producto.put(CENTRODECOSTO, detalle.get(CENTRODECOSTO_ID));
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
    public Map<String, Object> cambiarStatusRedis(Long idXMLCambiarEstatus, Integer nuevoEstatus, String periodo, String ejercicio, HttpServletRequest request) {

//        try {
//            if (idXMLCambiarEstatus == null) {
//                return cambiarEstatusTodos(nuevoEstatus, periodo + "-" + ejercicio, request);
//            }
//            procesarCambioDeEstatusPorFactura(idXMLCambiarEstatus, nuevoEstatus, request);
//
//            logger.log(Level.INFO, "Estados de xml temporales: {0}", cacheTemporalRedis.obtenerTodosLosEstatus());
            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
//
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
//            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
//
//        }
    }
    private void procesarCambioDeEstatusPorFactura(List<Long> idsFacturas, Integer nuevoEstatus, HttpServletRequest request) {

        idsFacturas.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(id -> {
                    Integer estatusActual = obtenerEstatusAnterior(id);
                    cacheTemporalRedis.moverEstatus(id, estatusActual, nuevoEstatus, request);
                });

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
            LocalDateTime fechaIncio = DateFormatUtils.stringALocalDateTimeMMYYYY(periodo);
            LocalDateTime fechaFin = DateFormatUtils.stringALocalDateTimeMMYYYY(periodo).plusMonths(1);
            List<Long> ids = datosCFDIXMLRepository.obtenerIdsXMLVigentes(fechaIncio, fechaFin);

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

    public Page<ProductosDTO> obtenerProductos(Long idDato, String producto, Pageable pageable) {
        return detallesXMLRepository.findProductos(idDato, producto, pageable)
                .map(ProductosProjection::toDto);
    }


    public Map<String, Object> getFacturaConProductoPaginado(Long idDatoXML, Integer pagina, String filtroProducto) {

        try {
            int pageSize = 5;
            if (pagina == null || pagina < 0) pagina = 0;

            Pageable pageable = PageRequest.of(pagina, pageSize);
            Page<ProductosDTO> productosDB = obtenerProductos(idDatoXML, filtroProducto, pageable);

            long total = productosDB.getTotalElements();

            if (total == 0){
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, Map.of());
            }

            List<ProductosDTO> productos = productosDB.getContent();

            boolean hayCambios = cacheTemporalRedis.existenCambiosCentroCostos();
            for (ProductosDTO producto : productos) {
                Long idProducto = producto.getIdDetalleXML();
                CentroDeCostosDTO cc = producto.getCentroDeCostos();
                if (cc == null) cc = new CentroDeCostosDTO();
                if (hayCambios){
                    cc = getCambiosCCRedis(producto, idProducto, cc);
                }
                if (cc.getId() != null && cc.getNombre() != null) {
                    producto.setCentroDeCostos(cc);
                } else {
                    producto.setCentroDeCostos(null);
                }
            }
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("totalElementos", total);
            respuesta.put("totalPaginas", productosDB.getTotalPages());
            respuesta.put("paginaActual", productosDB.getNumber());
            respuesta.put("productos", productos);

            return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, respuesta);
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  e.getMessage());
        }
    }

    private CentroDeCostosDTO getCambiosCCRedis(ProductosDTO producto, Long idProducto, CentroDeCostosDTO cc) {
        Long idCentroCosto = obtenerCentroCostoDeRedis(idProducto);

        if (idCentroCosto == null){
            cc.setId(null);
            cc.setNombre(null);
        } else if (idCentroCosto == -1){
            cc = producto.getCentroDeCostos();
            if (cc == null) cc = new CentroDeCostosDTO();
        } else {
            cc.setId(idCentroCosto);
            cc.setNombre(detallesXMLRepository.findNombreCentroCosto(idCentroCosto));
        }
        return cc;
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
    public Map<String, Object> getDetalleFacturaPaginado(Long idFacturaActual, boolean izquierda, boolean derecha, boolean reembolso) {
        if (idFacturaActual == null || idFacturaActual == 0) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO,  KEY_MENSAJE, "ID de factura vacío");
        }

        try{
            List<Long> listaFacturasMaestra = obtenerListaDeFacturasDesdeCache();
            logger.log(Level.INFO, "LISTA PROCESADA: {0}", listaFacturasMaestra);

            int indexActual = listaFacturasMaestra.indexOf(idFacturaActual);
            if (indexActual == -1 && !reembolso) {
                return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "Esta factura ya no coincide con tus filtros.");
            }

            Long idFacturaAMostrar = idFacturaActual;

            if (izquierda) {
                if (indexActual > 0) {
                    idFacturaAMostrar = listaFacturasMaestra.get(indexActual - 1);
                }else if (indexActual == 0) {
                    idFacturaAMostrar = listaFacturasMaestra.get(listaFacturasMaestra.size() - 1);
                }
            } else if (derecha){
                if (indexActual < (listaFacturasMaestra.size() - 1)) {
                    idFacturaAMostrar = listaFacturasMaestra.get(indexActual + 1);
                }else if (indexActual == (listaFacturasMaestra.size() - 1)) {
                    idFacturaAMostrar = listaFacturasMaestra.get(0);
                }
            }
            FacturasDTO facturaDto = datosCFDIXMLRepository.findFacturaProjectionbyId(idFacturaAMostrar).toDto();
            CentroDeCostosDTO cc = facturaDto.getCentroDeCostos();
            List<Long> ccDetalles = centroDeCostoRepository.obtenerCentroDeCostosDetalles(idFacturaAMostrar);
            if(ccDetalles.size() > 1){
                cc.setId(0L);
                cc.setNombre(CADENA_VARIOS);
            }else{
                cc.setId(ccDetalles.get(0));
                cc.setNombre(centroDeCostoRepository.getNameByID(ccDetalles.get(0)));
            }

            if (!cacheTemporalRedis.existenCambiosCentroCostos()){
                return Map.of(KEY_ESTATUS, CODIGO_EXITO,  KEY_RESULTADO, facturaDto);

            }

            String nombreCentroCosto = "";

            Long idCentroCosto = obtenerCentroCostoResumido(idFacturaAMostrar);
            if (idCentroCosto == null){
                nombreCentroCosto = null;
            }else if (idCentroCosto == -1L){
                idCentroCosto = null;
                nombreCentroCosto = CADENA_VARIOS;
            }else if (idCentroCosto > 0) {
                nombreCentroCosto = detallesXMLRepository.findNombreCentroCosto(idCentroCosto);
            }
            cc = facturaDto.getCentroDeCostos();
            cc.setNombre(nombreCentroCosto);
            cc.setId(idCentroCosto);
            facturaDto.setCentroDeCostos(cc);

            return Map.of(KEY_ESTATUS, CODIGO_EXITO,  KEY_RESULTADO, facturaDto);
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_NAVEGACION);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  "Error en navegacion");
        }
    }

    @Override
    public Map<String, Object> getDetalleFacturaPaginadoV2(List<Long> idFacturas) {
        if (idFacturas.isEmpty()) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO,  KEY_MENSAJE, "ID de factura vacío");
        }

        try{

            Long indexActual = idFacturas.get(2);
            if (indexActual == -1) {
                return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS, KEY_MENSAJE, "Esta factura ya no coincide con tus filtros.");
            }

            Long idFacturaAMostrar = (long) indexActual;

            FacturasDTO facturaDto = datosCFDIXMLRepository.findFacturaProjectionbyId(idFacturaAMostrar).toDto();

            if (!cacheTemporalRedis.existenCambiosCentroCostos()){
                return Map.of(KEY_ESTATUS, CODIGO_EXITO,  KEY_RESULTADO, facturaDto);
            }

            String nombreCentroCosto = null;

            Long idCentroCosto = obtenerCentroCostoResumido(idFacturaAMostrar);
            if (idCentroCosto != null && idCentroCosto == -1L){
                idCentroCosto = null;
                nombreCentroCosto = CADENA_VARIOS;
            }else if (idCentroCosto != null && idCentroCosto > 0) {
                nombreCentroCosto = detallesXMLRepository.findNombreCentroCosto(idCentroCosto);
            }

            CentroDeCostosDTO cc = facturaDto.getCentroDeCostos();
            cc.setNombre(nombreCentroCosto);
            cc.setId(idCentroCosto);
            facturaDto.setCentroDeCostos(cc);

            return Map.of(KEY_ESTATUS, CODIGO_EXITO,  KEY_RESULTADO, facturaDto);
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_NAVEGACION);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  MENSAJE_ERROR_NAVEGACION);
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
            List<IdentificacionXMLConsulta> listaCopiadaDeRedis = obtenerListaDesdeCache();

            if (listaCopiadaDeRedis.isEmpty()) {
                return Collections.emptyList();
            }
            Set<Long> idsDeFacturaUnicos = new LinkedHashSet<>();

            for (IdentificacionXMLConsulta fila : listaCopiadaDeRedis) {
                Long idDato = fila.getIdDatoCfdiXml();

                if (idDato != null) {
                    idsDeFacturaUnicos.add(idDato);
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
        return USER_CACHE_PREFIX + correo + KEY_LISTA_FACTURAS + rfcUsuario;
    }

    private List<IdentificacionXMLConsulta> calcularListaCompletaRedis(FiltroIdentificacionXML filtrosDTO,
                                                                       DateFilterIdentificacionXML dateFilter,
                                                                       Integer estatus) {

//        Integer formaPago = filtrosDTO.getForma() != null ? Integer.parseInt(filtrosDTO.getForma()) : null;
//
//        List<Map<String, Object>> listaCompleta =
//                datosCFDIXMLRepository.obtenerFacturasSinPaginacion(dateFilter.getEmisionInicio(), dateFilter.getEmisionFin(),
//                                      dateFilter.getTimbradoInicio(), dateFilter.getTimbradoFin(), filtrosDTO.getSerieFolio(),
//                                      filtrosDTO.getEmisor(), filtrosDTO.getUso(), filtrosDTO.getTipo(), filtrosDTO.getMetodo(),
//                                      formaPago, filtrosDTO.getNombre(), estatus, false);
//
//        List<IdentificacionXMLConsulta> listaLimpia = convertirAListaModificable(listaCompleta);
//
//
//        return fusionarConRedis(listaLimpia,  filtrosDTO, dateFilter, estatus);
        return new ArrayList<>();
    }

    private Page<IdentificacionXMLConsulta> listaPaginadaXML(FiltroIdentificacionXML filtrosDTO,
                                                             DateFilterIdentificacionXML dateFilter,
                                                             Integer estatus, int pagina) {

        Integer formaPago = filtrosDTO.getForma() != null ? Integer.parseInt(filtrosDTO.getForma()) : null;

        Page<IdentificacionXMLConsulta> consultaXML = convertirAListaModificable(
                datosCFDIXMLRepository.obtenerFacturasSinPaginacion(dateFilter.getEmisionInicio(), dateFilter.getEmisionFin(),
                        dateFilter.getTimbradoInicio(), dateFilter.getTimbradoFin(), filtrosDTO.getSerieFolio(),
                        filtrosDTO.getEmisor(), filtrosDTO.getUso(), filtrosDTO.getTipo(), filtrosDTO.getMetodo(),
                        formaPago, filtrosDTO.getNombre(), estatus, false, PageRequest.of(pagina, 30)));

        // return fusionarConRedis(listaLimpia,  filtrosDTO, dateFilter, estatus);

        return consultaXML;
    }


    /**
     * Orquestador principal: Toma la lista de la BD, la fusiona con Redis
     * y la filtra para devolver la "copia fiel" que verá el front-end.
     */
    private List<IdentificacionXMLConsulta> fusionarConRedis(List<IdentificacionXMLConsulta> listOriginalDB, FiltroIdentificacionXML filtrosDTO,
                                                             DateFilterIdentificacionXML dateFilter, Integer estatus) {

        Map<Long, Integer> mapaEstatusTemporales = cargarMapaEstatusTemporales();

        if (mapaEstatusTemporales.isEmpty()) {
            return new ArrayList<>(listOriginalDB);
        }

        Set<Long> idsYaProcesados = new HashSet<>();

        enriquecerLista(listOriginalDB, mapaEstatusTemporales, idsYaProcesados);
        adherirFilasFaltantes(listOriginalDB, mapaEstatusTemporales, idsYaProcesados, filtrosDTO, dateFilter);

        listOriginalDB = filtrarListaFinal(listOriginalDB, estatus);

        return listOriginalDB;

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
    private void enriquecerLista(List<IdentificacionXMLConsulta> lista,
                                                      Map<Long, Integer> mapaEstatusTemporales,
                                                      Set<Long> idsYaProcesados) {

        for (IdentificacionXMLConsulta filaOriginal : lista) {
            Long idDeFila = filaOriginal.getIdDatoCfdiXml();
            if (idDeFila == null) continue;
            Integer estatusTemporal = mapaEstatusTemporales.get(idDeFila);

            if (estatusTemporal != null) {
                filaOriginal.setEstatus(estatusTemporal);
            }
            idsYaProcesados.add(idDeFila);
        }
    }


    /**
     * 3. ADHERIR: Encuentra IDs en Redis que no estaban en la lista de la BD,
     * los busca en la BD (aplicando los filtros) y los enriquece.
     */
    private void adherirFilasFaltantes(List<IdentificacionXMLConsulta> listaOriginal,
                                                                  Map<Long, Integer> mapaEstatusTemporales, Set<Long> idsYaProcesados,
                                                                  FiltroIdentificacionXML filtrosDTO, DateFilterIdentificacionXML dateFilter) {

        List<Long> idsPorAdherir = new ArrayList<>();
        for (Long idTemporal : mapaEstatusTemporales.keySet()) {
            if (!idsYaProcesados.contains(idTemporal)) {
                idsPorAdherir.add(idTemporal);
            }
        }
        if (idsPorAdherir.isEmpty()) {
            return;
        }

        logger.log(Level.INFO, "Adhiriendo {0} IDs de Redis que coinciden con el filtro", idsPorAdherir.size());

        Integer formaPago = filtrosDTO.getForma() != null ? Integer.parseInt(filtrosDTO.getForma()) : null;

        List<IdentificacionXMLConsulta> filasEncontradas =
                datosCFDIXMLRepository.obtenerDatosCfdi(idsPorAdherir, dateFilter.getEmisionInicio(), dateFilter.getEmisionFin(),
                        dateFilter.getTimbradoInicio(), dateFilter.getTimbradoFin(), filtrosDTO.getSerieFolio(),
                        filtrosDTO.getEmisor(), filtrosDTO.getUso(), filtrosDTO.getTipo(), filtrosDTO.getMetodo(),
                        formaPago, filtrosDTO.getNombre(), null, false, Pageable.unpaged());

        for (IdentificacionXMLConsulta filaNueva : filasEncontradas) {
            Long idNuevo = filaNueva.getIdDatoCfdiXml();
            Integer estatusTemp = mapaEstatusTemporales.get(idNuevo);
            if (estatusTemp != null) {
                filaNueva.setEstatus(estatusTemp);
            }
            listaOriginal.add(filaNueva);
        }
    }

    /**
     * 4. FILTRAR: Toma la lista consolidada y aplica el filtro final
     * basado en la lógica de negocio .
     */
    private List<IdentificacionXMLConsulta> filtrarListaFinal(List<IdentificacionXMLConsulta> listaOriginal, Integer estado) {
        if (estado == null) return listaOriginal;

        Set<Integer> estatusPermitidos = new HashSet<>();
        if (estado == 0) {
            estatusPermitidos.add(0);
        }
        else if (estado == 3) {
            estatusPermitidos.addAll(Set.of(1,3));
        }
        return listaOriginal.stream()
                .filter(fila -> {
                    Integer estatus = fila.getEstatus();
                    if (estatus == null) return false;
                    return estatusPermitidos.contains(estatus);
                }).toList();
    }

    private Page<IdentificacionXMLConsulta> paginarListaEnMemoria(List<IdentificacionXMLConsulta> listaCompleta, Pageable pageable) {
        int total = listaCompleta.size();
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), total);
        List<IdentificacionXMLConsulta> subList;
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
    private Page<IdentificacionXMLConsulta> convertirAListaModificable(Page<Map<String, Object>> listaDeSoloLectura) {
        if (listaDeSoloLectura == null) {
            return Page.empty();
        }
        List<IdentificacionXMLConsulta> resultado = new ArrayList<>();
        listaDeSoloLectura.forEach(xml -> {
            IdentificacionXMLConsulta consulta = objectMapper.convertValue(xml, IdentificacionXMLConsulta.class);
            Long idDato = consulta.getIdDatoCfdiXml();
            List<Long> cc = centroDeCostoRepository.obtenerCentroDeCostosDetalles(idDato);
            if (cc.size() > 1) {
                consulta.setCentroDeCosto(CADENA_VARIOS);
                consulta.setIdCentroCosto(0L);
            }
            resultado.add(consulta);
        });
        return new PageImpl<>(resultado, listaDeSoloLectura.getPageable(), listaDeSoloLectura.getTotalElements());
    }

    /**
     * Obtiene el total de cfdis en la bd q corresponden al mes y año y cuantos de esos están verificados
     * @return json
     */
    @Override
    public Map<String, Object> obtenerEstadisticasCache() {
        try {
            List<IdentificacionXMLConsulta> listaMaestraCompleta = obtenerListaDesdeCache();


            if (listaMaestraCompleta.isEmpty()) {
                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_RESULTADO, Map.of("totalRegistros", 0, "totalVerificados", 0));
            }

            int totalRegistros = listaMaestraCompleta.size();

            AtomicBoolean tieneIncidencias = new AtomicBoolean(false);
            long totalVerificados = listaMaestraCompleta.stream()
                    .filter(fila -> {
                        Integer estatus = fila.getEstatus();
                        if (estatus == null) return false;
                        Integer advertencia = fila.getAdvertencia();
                        if (advertencia == 1) tieneIncidencias.set(true);
                        return Integer.valueOf(3).equals(estatus);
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
    private List<IdentificacionXMLConsulta> obtenerListaDesdeCache() {
        try {
            String cacheKey = getCacheNavegacionKey();
            String json = (String) redisTemplate.opsForValue().get(cacheKey);

            if (json == null || json.isBlank()) return Collections.emptyList();

            List<IdentificacionXMLConsulta> listaRedis = objectMapper.readValue(json, new TypeReference<>(){});

            return listaRedis != null ? listaRedis : Collections.emptyList();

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
    public Map<String, Object> verificarFacturasMasivamente(VerificacionMasivaRequestDTO payload, HttpServletRequest request) {
        Map<String, Object> respuesta;
        List<Long> idsFacturas = resolverIdsFacturas(payload);

        if (idsFacturas == null || idsFacturas.isEmpty()) {
            return Map.of(KEY_ESTATUS, CODIGO_VACIO, KEY_MENSAJE, "No se seleccionaron facturas para verificar.");
        }

        final Integer ESTATUS_VERIFICADO = 3;
        try {
            respuesta = new HashMap<>(guardarCentrosCostoDB());
            guardarEstatusRedisADB(idsFacturas, ESTATUS_VERIFICADO);
            respuesta.put(KEY_MENSAJE, "Datos guardados");
            return respuesta;

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en verificación masiva", e);
            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
        }

    }

    private List<Long> resolverIdsFacturas(VerificacionMasivaRequestDTO payload) {
        if (payload == null || payload.getMode() == null) {
            throw new IllegalArgumentException("Debe indicar el mode de la verificacion masiva.");
        }

        return switch (payload.getMode()) {
            case ALL -> obtenerIdsPorPeriodoEjercicioEmision(payload);
            case SELECTED_IDS -> {
                List<Long> ids = normalizarIds(payload.getIds());
                if (ids.isEmpty()) {
                    throw new IllegalArgumentException("Debe enviar ids para el mode seleccionado.");
                }
                yield ids;
            }
            case INDETERMINATE -> {
                Set<Long> idsExcluidos = new HashSet<>(normalizarIds(payload.getIds()));
                yield obtenerIdsPorPeriodoEjercicioEmision(payload).stream()
                        .filter(id -> !idsExcluidos.contains(id))
                        .toList();
            }
        };
    }

    private List<Long> obtenerIdsPorPeriodoEjercicioEmision(VerificacionMasivaRequestDTO payload) {
        if (payload.getPeriodo() == null || payload.getEjercicio() == null) {
            throw new IllegalArgumentException("Debe enviar periodo y ejercicio para el mode seleccionado.");
        }
        if (payload.getPeriodo() < 1 || payload.getPeriodo() > 12) {
            throw new IllegalArgumentException("El periodo debe estar entre 1 y 12.");
        }

        String periodoEjercicio = String.format("%02d-%04d", payload.getPeriodo(), payload.getEjercicio());
        LocalDateTime emisionInicio = DateFormatUtils.stringALocalDateTimeMMYYYY(periodoEjercicio);
        LocalDateTime emisionFin = emisionInicio.plusMonths(1);

        return datosCFDIXMLRepository.obtenerIdsXMLPorFechaEmision(emisionInicio, emisionFin).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Long> normalizarIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * Guarda lo de redis en la base de datos y borra el cache, menos la lista de facturas
     * @return mapa de estados
     */
    @Override
    public Map<String, Object> guardadoAutomatico() {
        Map<String, Object> respuesta = Map.of();
//        try {
//            respuesta = new HashMap<>(guardarCentrosCostoDB());
//            guardarEstatusRedisADB();
//            String email = TenantContext.getCurrentUser();
//            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + KEY_ESTATUS_TEMPORAL);
//            if (keys != null && !keys.isEmpty()) {
//                redisTemplate.delete(keys);
//            }
//            if (!respuesta.containsKey(KEY_MENSAJE)) {
//                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
//            }
//            respuesta.put(KEY_MENSAJE, "Datos guardados");
//            return respuesta;
//
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, "Error al guardar", e);
//            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
//        }
        respuesta.put(KEY_MENSAJE, "Datos guardados");
        return respuesta;
    }

    /**
     * Guarda lo de redis en la base de datos y borra el cache de redis
     * @return mapa de estado
     */
    @Override
    public Map<String, Object> finalizar() {
        Map<String, Object> respuesta = new HashMap<>();
//        try {
//            respuesta = new HashMap<>(guardarCentrosCostoDB());
//            guardarEstatusRedisADB();
//            //borrar cache
//            String email = TenantContext.getCurrentUser();
//            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + KEY_ESTATUS_TEMPORAL);
//            redisTemplate.delete(USER_CACHE_PREFIX + email + KEY_LISTA_FACTURAS + TenantContext.getCurrentTenant()); // aqui si se borra la lista de navegacion
//            if (keys != null && !keys.isEmpty()) {
//                redisTemplate.delete(keys);
//            }
//            if (!respuesta.containsKey(KEY_MENSAJE)) {
//                return Map.of(KEY_ESTATUS, CODIGO_EXITO, KEY_MENSAJE, MENSAJE_EXITO);
//            }
            respuesta.put(KEY_MENSAJE, "Datos guardados");
//            return respuesta;
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, "Error al guardar", e);
//            return Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE, e.getMessage());
//        }
        return respuesta;
    }

    /**
     * Borra lo del cache de redis sin guardar en la base de datos
     * @return
     */
    @Override
    public Map<String, Object> descartarCambios() {
        try {
            String email = TenantContext.getCurrentUser();
            redisTemplate.delete(USER_CACHE_PREFIX + email + KEY_LISTA_FACTURAS + TenantContext.getCurrentTenant());
            Set<String> keys = redisTemplate.keys(USER_CACHE_PREFIX + email + KEY_ESTATUS_TEMPORAL);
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
    private void guardarEstatusRedisADB(List<Long> idsFacturas, Integer estatus){
        if (estatus == null) {
            throw new IllegalArgumentException("Debe indicar el estatus a guardar.");
        }

        List<Long> idsNormalizados = normalizarIds(idsFacturas);
        if (idsNormalizados.isEmpty()) {
            logger.log(Level.INFO, "No hay estatus por guardar.");
            return;
        }

        datosCFDIXMLRepository.modificarVariosEstatus(idsNormalizados, estatus);
        logger.log(Level.INFO, "Estatus guardados correctamente. {0} XML actualizados a estatus {1}",
                new Object[]{idsNormalizados.size(), estatus});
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
