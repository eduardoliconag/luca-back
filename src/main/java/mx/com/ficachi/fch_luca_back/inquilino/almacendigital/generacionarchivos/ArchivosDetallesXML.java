package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xwpf.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTcPr;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.logging.Level;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Component
public class ArchivosDetallesXML {
    private final DetallesXMLRepository detallesXMLRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final EmpresaRepository empresaRepository;
    private final CatalogoFormaPagoRepository catalogoFormaPagoRepository;
    private final TipoRegimenRepository tipoRegimenRepository;
    private final DomicilioRepository domicilioRepository;
    private static final Logger logger = LoggerFactory.getLogger(ArchivosDetallesXML.class.getName());


    @Autowired
    public ArchivosDetallesXML(DetallesXMLRepository detallesXMLRepository, DatosCFDIXMLRepository datosCFDIXMLRepository,
                               EmpresaRepository empresaRepository, CatalogoFormaPagoRepository catalogoFormaPagoRepository,
                               TipoRegimenRepository tipoRegimenRepository, DomicilioRepository domicilioRepository) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.empresaRepository = empresaRepository;
        this.catalogoFormaPagoRepository = catalogoFormaPagoRepository;
        this.tipoRegimenRepository = tipoRegimenRepository;
        this.domicilioRepository = domicilioRepository;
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
                fuenteCabecera.setColor(Font.COLOR_NORMAL);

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

                aplicarCabecera(hoja, columnas, estiloCabecera);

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
                        setCell(fila, columna, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimal);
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
                        setCell(fila, columna, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimalPadre);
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

    private static void aplicarCabecera(XSSFSheet hoja, String[] columnas, XSSFCellStyle estiloCabecera) {
        Row cabecera = hoja.createRow(0);
        for (int i = 0; i < columnas.length; i++) {
            Cell cell = cabecera.createCell(i);
            cell.setCellValue(columnas[i]);
            cell.setCellStyle(estiloCabecera);
            hoja.autoSizeColumn(i);
        }
    }

    @NotNull
    private static XSSFCellStyle crearEstiloDecimal(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("\"$\"#,##0.00"));
        return estiloDecimal;
    }
    @NotNull
    private static XSSFCellStyle crearEstiloDecimalPadre(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("\"$\"#,##0.00"));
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
            cell.setCellValue(decimalValue.doubleValue());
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

    public void reemplazarTextoEnPlantilla(XWPFDocument doc, Map<String, String>datos) {

        for(XWPFParagraph parrafo : doc.getParagraphs()) {
            reemplazarTextoENParrafo(parrafo, datos, false);
        }

        for(XWPFTable tabla : doc.getTables()) {
            for(XWPFTableRow fila : tabla.getRows()) {
                for(XWPFTableCell celda : fila.getTableCells()) {
                    for(XWPFParagraph parrafo : celda.getParagraphs()) {
                        reemplazarTextoENParrafo(parrafo, datos, false);
                    }
                }
            }
        }

        for (XWPFHeader header : doc.getHeaderList()) {
            for (XWPFParagraph parrafo : header.getParagraphs()) {
                reemplazarTextoENParrafo(parrafo, datos, true);
            }

            for (XWPFTable tabla : header.getTables()) {
                for (XWPFTableRow fila : tabla.getRows()) {
                    for (XWPFTableCell celda : fila.getTableCells()) {
                        for (XWPFParagraph parrafo : celda.getParagraphs()) {
                            reemplazarTextoENParrafo(parrafo, datos, true);
                        }
                    }
                }
            }
        }

        for (XWPFFooter footer : doc.getFooterList()) {
            for (XWPFParagraph parrafo : footer.getParagraphs()) {
                reemplazarTextoENParrafo(parrafo, datos, false);
            }

            for (XWPFTable tabla : footer.getTables()) {
                for (XWPFTableRow fila : tabla.getRows()) {
                    for (XWPFTableCell celda : fila.getTableCells()) {
                        for (XWPFParagraph parrafo : celda.getParagraphs()) {
                            reemplazarTextoENParrafo(parrafo, datos, false);
                        }
                    }
                }
            }
        }
    }

    public void reemplazarTextoENParrafo(XWPFParagraph parrafo, Map<String, String>datos, boolean header) {

        List<XWPFRun> runs = parrafo.getRuns();

        if (runs == null || runs.isEmpty()) return;

        StringBuilder textoParrafo = new StringBuilder();

        for (XWPFRun run : runs) {
            String texto = run.getText(0);
            textoParrafo.append(texto);
        }
        String textoCompleto = textoParrafo.toString();
        boolean contienePlaceholder = false;

        for(String key : datos.keySet()) {
            if (textoCompleto.contains(key)) {
                textoCompleto = textoCompleto.replace(key, datos.get(key));
                contienePlaceholder = true;
            }
        }

        if(contienePlaceholder) {
            for(int i = runs.size() - 1; i >= 0; i--) {
                parrafo.removeRun(i);
            }

            XWPFRun nuevoRun = parrafo.createRun();
            nuevoRun.setText(textoCompleto);

            if(header){
                nuevoRun.setFontSize(14);
                nuevoRun.setFontFamily("Arial");
                nuevoRun.setBold(true);
                nuevoRun.setColor("000000");

            }else {
                nuevoRun.setFontSize(9);
                nuevoRun.setFontFamily("Open Sans");
            }
        }
    }

    public ByteArrayOutputStream generarConPlantilla(int idDetalleXML) throws IOException {

        int idDatoCFDIXML = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        List<Map<String, Object>> detallesXML = detallesXMLRepository.obtenerDetalleXML(idDatoCFDIXML);
        Map<String, Object> datoCFDI = datosCFDIXMLRepository.obtenerCFDI(idDatoCFDIXML);

        String tipoComprobante = String.valueOf(datoCFDI.get("tipo_comprobante"));
        String ruta = "C:\\srv\\luca_files\\IMP_Plantilla\\";

        if(tipoComprobante.equals("E") || tipoComprobante.equals("I")) {
            int cantidadDescuentos = 0;

            for (Map<String, Object> detalle : detallesXML) {
                BigDecimal descuento =  (BigDecimal) detalle.get("descuento");
                if (descuento.compareTo(BigDecimal.ZERO) > 0) {
                    cantidadDescuentos++;
                }
            }

            if (cantidadDescuentos == 0) {
                ruta = ruta + "Plantilla-Representación CFDI - Ingreso - Egreso .docx";
            }else{
                ruta = ruta + "Plantilla-Representación CFDI - Ingreso - Egreso - con descuentos .docx";
            }
        }else{
            ruta = ruta + "Plantilla-Representación CFDI - Pagos.docx";
        }

        try {
            InputStream templateStream = new FileInputStream(ruta);
            XWPFDocument doc = new XWPFDocument(templateStream);
            String razonSocialConRegimenSocietario = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
            String razonSocialONombre = datoCFDI.get("razon_social") != null ?
                    String.valueOf(datoCFDI.get("razon_social")) : String.valueOf(datoCFDI.get("nombre_completo"));

            String formaDePago = obtenerFormaDePago(datoCFDI);
            String metodoPago = obtenerMetodoPago(datoCFDI);
            String serieFolio = combinarSerieFolio(datoCFDI.get("serie"), datoCFDI.get("folio"));
            String regimenFiscal = tipoRegimenRepository.obtenerRegimenFiscal((Integer) datoCFDI.get("id_tipo_regimen"));
            long idEmpresaActual = empresaRepository.obtenerEmpresaPorUrl(TenantContext.getCurrentTenant());
            String domicilio = domicilioRepository.obtenerDomicilio(idEmpresaActual);
            BigDecimal trasladado = ((BigDecimal) datoCFDI.get("impuestos_trasladado_iva"))
                    .add((BigDecimal) datoCFDI.get("impuesto_trasladado_ieps"))
                    .add((BigDecimal) datoCFDI.get("impuestos_trasladado_local"));
            BigDecimal retenido = ((BigDecimal) datoCFDI.get("impuestos_retenido_iva"))
                    .add((BigDecimal) datoCFDI.get("impuesto_retenido_isr"))
                    .add((BigDecimal) datoCFDI.get("impuesto_retenido_ieps"))
                    .add((BigDecimal) datoCFDI.get("impuestos_retenido_local"));
            BigDecimal subtotal = datoCFDI.get("subtotal") != null ? (BigDecimal) datoCFDI.get("subtotal") : BigDecimal.ZERO;
            tipoComprobante = switch (tipoComprobante) {
                case "I" -> "I - Ingreso";
                case "E" -> "E - Egreso";
                default -> "P - Pago";
            };

            Map<String, String> datos = new HashMap<>();
            datos.put("{{razonSocialRegimenSocietario}}", razonSocialConRegimenSocietario);
            datos.put("{{emisor}}", razonSocialONombre);
            datos.put("{{tipoComprobante}}", tipoComprobante);
            datos.put("{{rfcEmisor}}", String.valueOf(datoCFDI.get("RFC_emisor")));
            datos.put("{{UUID}}", String.valueOf(datoCFDI.get("id_catalogo_cfdi")));
            datos.put("{{fechaEmision}}", String.valueOf(datoCFDI.get("fecha_emision")));
            datos.put("{{codigoPostal}}", datoCFDI.get("lugar_expedicion") != null ? String.valueOf(datoCFDI.get("lugar_expedicion")) : "");
            datos.put("{{regimenFiscal}}", regimenFiscal);
            datos.put("{{serieFolio}}", serieFolio);
            datos.put("{{formaDePago}}", formaDePago);
            datos.put("{{metodoDePago}}", metodoPago);
            datos.put("{{moneda}}", String.valueOf(datoCFDI.get("id_moneda")));
            datos.put("{{razonSocial}}", razonSocialConRegimenSocietario);
            datos.put("{{rfcReceptor}}", String.valueOf(datoCFDI.get("RFC_receptor")));
            datos.put("{{domicilioEmpresaActual}}", domicilio);
            datos.put("{{UsoCFDI}}", String.valueOf(datoCFDI.get("id_catalogo_uso_cfdi")));
            datos.put("{{subtotal}}",  formatoPesos.format(subtotal));
            datos.put("{{trasladado}}",  formatoPesos.format(trasladado));
            datos.put("{{retenido}}",  formatoPesos.format(retenido));
            datos.put("{{total}}",  formatoPesos.format(datoCFDI.get("total")));

            List<Map<String, String>> productos = new ArrayList<>();
            int num = 1;
            for (Map<String, Object> detalle : detallesXML) {
                Map<String, String> producto = new HashMap<>();
                producto.put("{{num}}", String.valueOf(num));
                producto.put("{{nombreProducto}}", String.valueOf(detalle.get("producto")));
                producto.put("{{medida}}", String.valueOf(detalle.get("id_unidad_medida")));
                producto.put("{{clave}}", String.valueOf(detalle.get("id_clave_producto_servicio")));
                producto.put("{{cantidad}}", String.valueOf(detalle.get("cantidad")));
                producto.put("{{precioU}}",  formatoPesos.format(detalle.get("precio_unitario")));
                producto.put("{{totalProd}}", formatoPesos.format(detalle.get("total")));

                productos.add(producto);
                num++;

            }
            reemplazarTablaImportes(doc, productos);
            reemplazarTextoEnPlantilla(doc, datos);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.write(baos);
            return baos;
        }catch (Exception e) {
            throw new IOException("Error al generar el archivo XML: " + e.getMessage());
        }
    }

    public void reemplazarTablaImportes(XWPFDocument doc, List<Map<String, String>> productos) {
        for (XWPFTable tabla : doc.getTables()) {
            List<XWPFTableRow> filas = tabla.getRows();
            for (int i = 0; i < filas.size(); i++) {
                XWPFTableRow fila = filas.get(i);

                // Verifica si esta fila contiene los placeholders de productos
                boolean esFilaEjemplo = fila.getTableCells().stream()
                        .anyMatch(celda -> celda.getText().contains("{{nombreProducto}}"));

                if (esFilaEjemplo) {
                    XWPFTableRow filaEjemplo = fila;

                    // Insertar productos reales
                    for (int j = 0; j < productos.size(); j++) {
                        Map<String, String> producto = productos.get(j);
                        XWPFTableRow nuevaFila = tabla.insertNewTableRow(i + j);

                        for (XWPFTableCell celdaEjemplo : filaEjemplo.getTableCells()) {
                            XWPFTableCell nuevaCelda = nuevaFila.addNewTableCell();
                            copiarFormatoCelda(celdaEjemplo, nuevaCelda);

                            String textoCelda = celdaEjemplo.getText();

                            boolean bold = textoCelda.equals("{{num}}");
                            for (Map.Entry<String, String> entry : producto.entrySet()) {
                                textoCelda = textoCelda.replace(entry.getKey(), entry.getValue());
                            }

                            XWPFParagraph p = nuevaCelda.getParagraphs().get(0);
                            p.setAlignment(celdaEjemplo.getParagraphs().get(0).getAlignment());

                            XWPFRun run = p.createRun();
                            if(bold) run.setBold(true);
                            run.setText(textoCelda);
                            run.setFontFamily("Open Sans");
                            run.setFontSize(9);
                        }
                    }

                    // Eliminar la fila de plantilla
                    tabla.removeRow(i + productos.size());
                    return;
                }
            }
        }
    }
    private static final DecimalFormat formatoPesos = new DecimalFormat("#,##0.00");

    private void copiarFormatoCelda(XWPFTableCell origen, XWPFTableCell destino) {
        // Copia las propiedades visuales de la celda (bordes, ancho, sombreado)
        if (origen.getCTTc().isSetTcPr()) {
            destino.getCTTc().setTcPr((CTTcPr) origen.getCTTc().getTcPr().copy());
        }

        // Copia alineación vertical si existe
        destino.setVerticalAlignment(origen.getVerticalAlignment());

        // (opcional) Copiar color de fondo
        String color = origen.getColor();
        if (color != null) {
            destino.setColor(color);
        }

        // No copiamos contenido de párrafos para evitar basura
    }

    private String obtenerFormaDePago(Map<String, Object> datoCFDI) {
        String formaDePago = datoCFDI.get("forma_pago") != null ? String.valueOf(datoCFDI.get("forma_pago")) : null;
        if (formaDePago != null) {
            formaDePago = catalogoFormaPagoRepository.obtenerFormasPago(Integer.valueOf(formaDePago));
        }else{
            formaDePago = "";
        }
        return formaDePago;
    }

    @NotNull
    private static String obtenerMetodoPago(Map<String, Object> datoCFDI) {
        String metodoPago = datoCFDI.get("metodo_pago")!= null ? String.valueOf(datoCFDI.get("metodo_pago")) : "";

        if (metodoPago.equals("PUE")) {
            metodoPago = "PUE – Pago en una sola Exhibición";
        } else if( metodoPago.equals("PPD")) {
            metodoPago = "PPD – Pago en Parcialidades o diferido";
        }
        return metodoPago;
    }

    public static String combinarSerieFolio(Object serie, Object folio) {
        String s = Objects.toString(serie, "").trim();
        String f = Objects.toString(folio, "").trim();
        return (!s.isEmpty() || !f.isEmpty()) ? (s + "-" + f).replaceAll("^-|-$|^-$", "") : "";
    }


}