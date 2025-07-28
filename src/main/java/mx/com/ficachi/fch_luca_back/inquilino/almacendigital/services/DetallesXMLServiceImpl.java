package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ClavesProductosServiciosRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ExportacionDetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class DetallesXMLServiceImpl implements DetallesXMLService {

    private final DetallesXMLRepository detallesXMLRepository;
    private final ExportacionDetallesXMLRepository exportacionDetallesXMLRepository;
    private final CentroDeCostoRepository centroDeCostoRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final ClavesProductosServiciosRepository clavesProductosServiciosRepository;
    private final ArchivoRepository archivoRepository;
    private static final Logger logger = LoggerFactory.getLogger(DetallesXMLServiceImpl.class.getName());


    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository,
                                  ExportacionDetallesXMLRepository exportacionDetallesXMLRepository,
                                  CentroDeCostoRepository centroDeCostoRepository,
                                  DatosCFDIXMLRepository datosCFDIXMLRepository,
                                  ClavesProductosServiciosRepository clavesProductosServiciosRepository,
                                  ArchivoRepository archivoRepository) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.exportacionDetallesXMLRepository = exportacionDetallesXMLRepository;
        this.centroDeCostoRepository = centroDeCostoRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.clavesProductosServiciosRepository = clavesProductosServiciosRepository;
        this.archivoRepository = archivoRepository;
    }

    public Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<>() {});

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
        String fecha;

        boolean esEmision = diaEmision != null;

        Integer estatus = null;
        boolean filtrarNulos = false;

        switch ((Integer) filtrosMap.getOrDefault("estatus", 1)) {
            case 1 -> estatus = 0;
            case 2 -> estatus = 1;
            case 3 -> estatus = 2;
            case 4 -> filtrarNulos = true; // estatus IS NULL
            case 5 -> estatus = null; // sin filtro

            default -> throw new IllegalStateException("Unexpected estatus: " + filtrosMap.get("estatus"));
        }

        Pageable pageable = PageRequest.of(page, 30);
        if(esEmision) {
            fecha = diaEmision + "-" + periodo + "-" + ejercicio;
            return detallesXMLRepository.obtenerDetallesXML(fecha, null,serieFolio, emisor, uso, tipo, metodo, formaPago, producto, centro, estatus, filtrarNulos, pageable);

        }else if(diaTimbrado != null){
            fecha = diaTimbrado + "-" + periodo + "-" + ejercicio;
            return detallesXMLRepository.obtenerDetallesXML(null, fecha, serieFolio, emisor, uso, tipo, metodo, formaPago, producto, centro, estatus, filtrarNulos, pageable);
        }

        fecha = periodo + "-" + ejercicio;
        return detallesXMLRepository.obtenerDetallesXML(fecha, fecha, serieFolio, emisor, uso, tipo, metodo, formaPago, producto, centro, estatus, filtrarNulos, pageable);

    }



    public List<Map<String, Object>> preprocesamientoCFDI(String filtro){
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
            if(emisoresGuardados.contains(emisor)){
                continue;
            }
            emisorMap.put(EXPORTACIONDETALLESXML_FECHA_EMISION, detalle.get(EXPORTACIONDETALLESXML_FECHA_EMISION));
            emisorMap.put(EXPORTACIONDETALLESXML_EMISOR_RFC, emisor);
            emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS_XML, detalle.get(EXPORTACIONDETALLESXML_ESTATUS_XML));
            emisorMap.put(EXPORTACIONDETALLESXML_USO, detalle.get(EXPORTACIONDETALLESXML_USO));
            emisorMap.put(EXPORTACIONDETALLESXML_TIPO, detalle.get(EXPORTACIONDETALLESXML_TIPO));
            emisorMap.put(EXPORTACIONDETALLESXML_METODO_PAGO, detalle.get(EXPORTACIONDETALLESXML_METODO_PAGO));
            emisorMap.put(EXPORTACIONDETALLESXML_FORMA_PAGO, detalle.get(EXPORTACIONDETALLESXML_FORMA_PAGO));
            emisorMap.put(EXPORTACIONDETALLESXML_UUID, detalle.get(EXPORTACIONDETALLESXML_UUID));
            emisorMap.put(EXPORTACIONDETALLESXML_SERIE_FOLIO, detalle.get(EXPORTACIONDETALLESXML_SERIE_FOLIO));
            emisorMap.put(EXPORTACIONDETALLESXML_CENTRO_COSTO, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO));
            emisorMap.put(EXPORTACIONDETALLESXML_SUBTOTAL, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL));
            emisorMap.put(EXPORTACIONDETALLESXML_DESCUENTO, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS));
            emisorMap.put(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR));
            emisorMap.put(EXPORTACIONDETALLESXML_TOTAL, detalle.get(EXPORTACIONDETALLESXML_TOTAL));

            List<Map<String, Object>> detallesProducto = exportacionDetallesXMLRepository.obtenerDetallesPorEmisor(emisor);
            List<Map<String, Object>> productos = new ArrayList<>();
            if (!detallesProducto.isEmpty()) {

                for(Map<String, Object> detalleProducto : detallesProducto) {
                    Map<String, Object> detalleProductoMap = new HashMap<>();
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_PRODUCTO, detalleProducto.get(EXPORTACIONDETALLESXML_PRODUCTO));
                    detalleProductoMap.put(EXPORTACIONDETALLESXML_CENTRO_COSTO, detalleProducto.get(EXPORTACIONDETALLESXML_CENTRO_COSTO));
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
            if(!productos.isEmpty()){
                emisores.addAll(productos);
            }
            emisoresGuardados.add(emisor);
        }
        return emisores;
    }

    public String armarNombreExcel(String periodo, String ejercicio){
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

    public ByteArrayInputStream comprimirArchivosExcel(List<ByteArrayInputStream> archivos, String nombreBase) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
             ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream)) {

            int contador = 1;
            for (ByteArrayInputStream archivo : archivos) {
                String nombreArchivo = nombreBase + "_" + contador + ".xlsx";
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
            logger.error("Error al comprimir archivos Excel", e);
            return null;
        }
    }

    public int verificacionMultiple(List<Integer> listaXML){
        for (int i = 0; i < listaXML.size(); i++) {
            Integer idDetalleXMl = listaXML.get(i);
            int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl);
            int nuevoEstatus;
            nuevoEstatus = estatusActual != 1 ? 1 : 0;
            datosCFDIXMLRepository.cambiarEstatus(i, nuevoEstatus);
        }
        return 0;
    }

    public int mandarAMetodos (Map<String, Object> detallesXML) {

        List<Integer> listaXML = new ArrayList<>((List<Integer>) detallesXML.get("verificacionMultiple"));
        verificacionMultiple(listaXML);

        return 0;
    }

    public int descartarXML(List<Long> idDetalleXMl) {
        int estatusDescartado = 2;
        try {
            for (int i = 0; i < idDetalleXMl.size(); i++) {
                idDetalleXMl.get(i);
                int estatusActual = datosCFDIXMLRepository.obtenerEstatusCFDI(idDetalleXMl.get(i));
                if(estatusActual == 2) {
                    estatusDescartado = 1;
                }
                datosCFDIXMLRepository.cambiarEstatus(i, estatusDescartado);
            }
            return 0;
        }catch (Exception e) {
            logger.error("Error al cambiar el estatus", e);
            return 5;
        }

    }

    public int cambiarEstatusCancelacion(long idDetalleXMl) {
        try {
            datosCFDIXMLRepository.cambiarEstatusCancelado(idDetalleXMl);
            return 0;
        } catch (Exception e) {
            logger.error("Error al cambiar el estatus", e);
            return 5;
        }
    }

    public int asignarCentrosDeCosto(long idDetalle, long idCentroCosto) {
        int idDetalleXMl = datosCFDIXMLRepository.obtenerIdDetallexml(idDetalle);
        Optional<DetallesXML> detallesXMLOpt = detallesXMLRepository.obtenerDetallesXML(idDetalleXMl);
        int centroDeCostoExistente = centroDeCostoRepository.findPorIdCentroDeCosto(idCentroCosto);

        // Validamos si NO existe el detalle o NO existe el centro de costo
        if (detallesXMLOpt.isEmpty() || centroDeCostoExistente == 0) {
            return 4;
        }

        DetallesXML detalle = detallesXMLOpt.get();
        detalle.setIdCentroCosto(idCentroCosto);
        detallesXMLRepository.save(detalle);
        return 0;
    }

    public Map<String, Object> mostrarDetallesXML(long idDetalleXML, String filtro){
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
        consulta.put("total", cfdi.get("total"));
        consulta.put("centroCosto", cfdi.get("total"));

        List<Map<String, Object>> productos = new ArrayList<>();
        for (int i = 0; i < detallesXML.size(); i++) {
            Map<String, Object> detalle = new HashMap<>(detallesXML.get(i));
            if (filtro != null && !detalle.get("producto").toString().toLowerCase().contains(filtro.toLowerCase())) {
                continue; // No coincide, lo ignoro
            }
            Map<String, Object> producto = new HashMap<>();
            String cantidad = formatoCantidad.format(new BigDecimal(String.valueOf(detalle.get("cantidad"))));
            BigDecimal precioUnitario = new BigDecimal(String.valueOf(detalle.get("precio_unitario")));
            BigDecimal total = new BigDecimal(String.valueOf(detalle.get("total")));

            String claveDescripcion = clavesProductosServiciosRepository.obtenerClaveDescripcion(detalle.get("id_clave_producto_servicio").toString());
            producto.put("#", i + 1);
            producto.put("idDetalleXML", detalle.get("id_detalle_xml"));
            producto.put("producto", detalle.get("producto"));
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

    public String descargarXML (Integer idDetalleXML) {
        int idDatosCFDI = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        String uuid = datosCFDIXMLRepository.obtenerIdCatalogoCFDI(idDatosCFDI);
        return archivoRepository.obtenerRutaArchivoPorNombre(uuid + ".xml");
    }
}
