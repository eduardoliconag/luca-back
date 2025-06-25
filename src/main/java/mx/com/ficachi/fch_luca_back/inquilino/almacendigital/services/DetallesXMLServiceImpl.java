package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DetallesXML;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.ExportacionDetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.jetbrains.annotations.NotNull;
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
import java.util.*;
import java.util.logging.Level;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class DetallesXMLServiceImpl implements DetallesXMLService {

    private final DetallesXMLRepository detallesXMLRepository;
    private final ExportacionDetallesXMLRepository exportacionDetallesXMLRepository;
    private static final Logger logger = LoggerFactory.getLogger(DetallesXMLServiceImpl.class.getName());
    private final CentroDeCostoRepository centroDeCostoRepository;

    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository,
                                  ExportacionDetallesXMLRepository exportacionDetallesXMLRepository,
                                  CentroDeCostoRepository centroDeCostoRepository) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.exportacionDetallesXMLRepository = exportacionDetallesXMLRepository;
        this.centroDeCostoRepository = centroDeCostoRepository;
    }

    public Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<Map<String, Object>>() {});

        String fecha = (String) filtrosMap.get("fecha");
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo = (String) filtrosMap.get("metodo");
        Integer formaPago = (Integer) filtrosMap.get("formaPago");
        String producto = (String) filtrosMap.get("nombre");
        Integer centro = (Integer) filtrosMap.get("centro");
        Integer estatus =  filtrosMap.get("estatus") != null ? (Integer) filtrosMap.get("estatus") : 1;
        Integer page = (Integer) filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;

        Pageable pageable = PageRequest.of(page, 30);
        return detallesXMLRepository.obtenerDetallesXML(fecha, emisor, uso, tipo, metodo, formaPago, producto, centro, estatus, pageable);
    }

    public List<ByteArrayInputStream> exportarDetallesXMLPorLotes(List<Map<String, Object>> detallesXML) {
        int filasPorHoja = 500;
        int hojasPorArchivo = 10;
        int filasPorArchivo = filasPorHoja * hojasPorArchivo;

        List<ByteArrayInputStream> archivos = new ArrayList<>();
        int totalRegistros = detallesXML.size();
        int totalArchivos = (int) Math.ceil((double) totalRegistros / filasPorArchivo);

        for (int archivoIndex = 0; archivoIndex < totalArchivos; archivoIndex++) {
            int inicioArchivo = archivoIndex * filasPorArchivo;
            int finArchivo = Math.min(inicioArchivo + filasPorArchivo, totalRegistros);

            List<Map<String, Object>> registrosArchivo = detallesXML.subList(inicioArchivo, finArchivo);

            archivos.add(exportarDetallesXML(registrosArchivo, filasPorHoja));
        }

        return archivos;
    }


    public ByteArrayInputStream exportarDetallesXML(List<Map<String, Object>> detallesXML, int filasPorHoja) {

        try{
            XSSFWorkbook workbook = new XSSFWorkbook();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int totalFilas = detallesXML.size();
            int totalHojas = (int) Math.ceil((double) totalFilas / filasPorHoja);

            for (int hojaIndex = 0; hojaIndex < totalHojas; hojaIndex++) {
                int inicio = hojaIndex * filasPorHoja;
                int fin = Math.min(inicio + filasPorHoja, totalFilas);
                XSSFSheet hoja = workbook.createSheet("XML-" + (hojaIndex + 1));

                XSSFFont fuenteCabecera = workbook.createFont();
                fuenteCabecera.setBold(true);
                fuenteCabecera.setColor(XSSFFont.COLOR_NORMAL);

                XSSFCellStyle estiloCabecera = crearEstiloCabecera(workbook, fuenteCabecera);
                XSSFCellStyle estiloIndicePadre = crearEstiloIndicePadre(workbook, fuenteCabecera);

                XSSFCellStyle estiloCuerpo = crearEstiloCuerpo(workbook);

                DataFormat formato = workbook.createDataFormat();
                XSSFCellStyle estiloDecimal = crearEstiloDecimal(workbook, estiloCuerpo, formato);
                XSSFCellStyle estiloDecimalPadre = crearEstiloDecimalPadre(workbook, estiloIndicePadre, formato);


                String[] columnas = {
                        "#", "Fecha", "Emisor - RFC", "Estatus", "Uso CFDI", "Tipo",
                        "Método Pago", "Forma Pago", "Producto", "UUID / Serie Folio",
                        "Serie - Folio", "Centro de Costos", "Subtotal", "Descuento",
                        "IVA Trasladado", "IEPS Trasladado", "IVA Retenido",
                        "ISR Retenido", "IEPS Retenido", "Total"
                };

                Row cabecera = hoja.createRow(0);
                for (int i = 0; i < columnas.length; i++) {
                    Cell cell = cabecera.createCell(i);
                    cell.setCellValue(columnas[i]);
                    cell.setCellStyle(estiloCabecera);
                    hoja.autoSizeColumn(i);
                }

                int indiceFila = 1;
                int indicePadre = 1;
                int indiceHijo = 1;

                for (int i = inicio; i < fin; i++) {
                    Map<String, Object> detalle = detallesXML.get(i);
                    Row fila = hoja.createRow(indiceFila++);
                    int columna = 0;

                    String emisorRFC = detalle.get(EXPORTACIONDETALLESXML_EMISOR_RFC) != null
                            ? detalle.get(EXPORTACIONDETALLESXML_EMISOR_RFC).toString()
                            : "-";

                    String indiceMostrar;
                    boolean esProducto = false;
                    if (!emisorRFC.equals("-")) {
                        indiceMostrar = String.valueOf(indicePadre);
                        indicePadre++;
                        indiceHijo = 1;
                    } else {
                        esProducto = true;
                        indiceMostrar = (indicePadre - 1) + "." + indiceHijo++;
                    }

                    if (esProducto) {
                        setCell(fila, columna++, indiceMostrar, estiloCabecera);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FECHA), estiloCuerpo);
                        setCell(fila, columna++, emisorRFC, estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_ESTATUS), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_USO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_TIPO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_METODO_PAGO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FORMA_PAGO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_PRODUCTO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_UUID), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SERIE_FOLIO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimal);
                    } else {
                        setCell(fila, columna++, indiceMostrar, estiloCabecera);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FECHA), estiloIndicePadre);
                        setCell(fila, columna++, emisorRFC, estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_ESTATUS), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_USO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_TIPO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_METODO_PAGO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FORMA_PAGO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_PRODUCTO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_UUID), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SERIE_FOLIO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimalPadre);
                    }
                }
                for (int i = 0; i < columnas.length; i++) {
                    hoja.autoSizeColumn(i);
                }
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
        catch (Exception e) {
            logger.error(e.getMessage(), e, Level.SEVERE);
            return null;
        }
    }

    @NotNull
    private static XSSFCellStyle crearEstiloDecimal(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("#,##0.00"));
        return estiloDecimal;
    }
    @NotNull
    private static XSSFCellStyle crearEstiloDecimalPadre(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("#,##0.00"));
        return estiloDecimal;
    }

    @NotNull
    private static XSSFCellStyle crearEstiloCuerpo(XSSFWorkbook workbook) {
        XSSFCellStyle estiloCuerpo = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 204, (byte) 255, (byte) 255}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estiloCuerpo.setFillForegroundColor(colorPersonalizado);
        estiloCuerpo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estiloCuerpo.setAlignment(HorizontalAlignment.CENTER);
        estiloCuerpo.setVerticalAlignment(VerticalAlignment.CENTER);
        estiloCuerpo.setBorderBottom(BorderStyle.THIN);
        estiloCuerpo.setBorderTop(BorderStyle.THIN);
        estiloCuerpo.setBorderLeft(BorderStyle.THIN);
        estiloCuerpo.setBorderRight(BorderStyle.THIN);
        estiloCuerpo.setWrapText(true);
        return estiloCuerpo;
    }

    @NotNull
    private static XSSFCellStyle crearEstiloCabecera(XSSFWorkbook workbook, XSSFFont fuenteCabecera) {
        XSSFCellStyle estiloCabecera = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 132, (byte) 151, (byte) 176}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estiloCabecera.setFillForegroundColor(colorPersonalizado);
        estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estiloCabecera.setFont(fuenteCabecera);
        estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
        estiloCabecera.setVerticalAlignment(VerticalAlignment.CENTER);
        estiloCabecera.setBorderBottom(BorderStyle.THIN);
        estiloCabecera.setBorderTop(BorderStyle.THIN);
        estiloCabecera.setBorderLeft(BorderStyle.THIN);
        estiloCabecera.setBorderRight(BorderStyle.THIN);
        estiloCabecera.setWrapText(true);
        return estiloCabecera;
    }
    @NotNull
    private static XSSFCellStyle crearEstiloIndicePadre(XSSFWorkbook workbook, XSSFFont fuenteCabecera) {
        XSSFCellStyle estilo = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 51, (byte) 153, (byte) 102}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estilo.setFillForegroundColor(colorPersonalizado);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setFont(fuenteCabecera);
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);
        return estilo;
    }


    private void setCell(Row row, int col, Object value, CellStyle style) {


        Cell cell = row.createCell(col);
        if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            BigDecimal decimalValue;
            if (value instanceof BigDecimal) {
                decimalValue = (BigDecimal) value;
            } else {
                decimalValue = new BigDecimal(value.toString());
            }
            cell.setCellValue("$" + decimalValue.doubleValue());
        } else if (value instanceof Date) {
            cell.setCellValue(convertirFecha(value.toString())); // o aplica formato si quieres
        } else {
            cell.setCellValue(value != null ? value.toString() : "-");
        }
        cell.setCellStyle(style);
    }

    public String convertirFecha(String fecha) {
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
        String[] soloFecha = fecha.split(" ");
        String fechaSinHora = soloFecha[0];
        String[] partes = fechaSinHora.split("-");
        if (partes.length != 3) throw new IllegalArgumentException("Fecha inválida");

        String dia = partes[2];
        String mes = meses.get(partes[1]);
        String anio = partes[0];

        if (mes == null) throw new IllegalArgumentException("Mes inválido");
        return dia + "-" + mes + "-" + anio; // yyyy-MM-dd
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
            emisorMap.put(EXPORTACIONDETALLESXML_FECHA, detalle.get(EXPORTACIONDETALLESXML_FECHA));
            emisorMap.put(EXPORTACIONDETALLESXML_EMISOR_RFC, emisor);
            emisorMap.put(EXPORTACIONDETALLESXML_ESTATUS, detalle.get(EXPORTACIONDETALLESXML_ESTATUS));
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

    public int asignarCentrosDeCosto(long idDetalleXMl, long idCentroCosto) {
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



}
