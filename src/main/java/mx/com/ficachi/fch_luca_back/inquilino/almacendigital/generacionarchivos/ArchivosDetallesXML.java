package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xwpf.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.logging.Level;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;


@Component
public class ArchivosDetallesXML {
    private final DetallesXMLRepository detallesXMLRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final EmpresaRepository empresaRepository;
    private final CatalogoFormaPagoRepository catalogoFormaPagoRepository;
    private static final Logger logger = LoggerFactory.getLogger(ArchivosDetallesXML.class.getName());


    @Autowired
    public ArchivosDetallesXML(DetallesXMLRepository detallesXMLRepository, DatosCFDIXMLRepository datosCFDIXMLRepository,
                               EmpresaRepository empresaRepository, CatalogoFormaPagoRepository catalogoFormaPagoRepository) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.empresaRepository = empresaRepository;
        this.catalogoFormaPagoRepository = catalogoFormaPagoRepository;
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


    public ByteArrayOutputStream GenerarDocumento(int idDetalleXML) throws Exception {

        Map<String, Object> detalleXML = detallesXMLRepository.obtenerDetalleXML(idDetalleXML);
        int idDatoCFDIXML = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        Map<String, Object> datoCFDI = datosCFDIXMLRepository.obtenerCFDI(idDatoCFDIXML);

        XWPFDocument doc = new XWPFDocument();
        String rutaLogo = "src\\main\\resources\\images\\logo_fch_soluciones.png";
        String razonSocial = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());

        generarEncabezado(doc, razonSocial, rutaLogo);

        String nombreArchivo = "test_" + razonSocial + ".docx";
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.write(out);
            System.out.println("Documento generado: " + nombreArchivo);
            return out;
        }

    }

    public void generarEncabezado(XWPFDocument doc, String razonSocial, String rutaLogo) throws Exception {
        XWPFTable table = doc.createTable(1,2);
        table.setWidth("100%");

        XWPFTableCell logo = table.getRow(0).getCell(0);
        logo.removeParagraph(0);
        XWPFParagraph parrafoLogo = logo.addParagraph();
        parrafoLogo.setAlignment(ParagraphAlignment.LEFT);

        XWPFRun runLogo = parrafoLogo.createRun();
        try(InputStream is  = new FileInputStream(rutaLogo)){
            runLogo.addPicture(is,
                    XWPFDocument.PICTURE_TYPE_PNG,
                    rutaLogo,
                    Units.toEMU(2.6),
                    Units.toEMU(1.62));
        } catch (IOException e) {
            throw new Exception(e);
        }

        XWPFTableCell tituloCell = table.getRow(0).getCell(1);
        tituloCell.removeParagraph(0);
        XWPFParagraph parrafoTitulo = tituloCell.addParagraph();
        parrafoTitulo.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun runTitulo = parrafoTitulo.createRun();
        runTitulo.setText("Comprobante de Pago");
        runTitulo.setFontFamily("Arial");
        runTitulo.setFontSize(8);
        runTitulo.setBold(true);


        XWPFParagraph parrafoEmpresa = doc.createParagraph();
        parrafoEmpresa.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun runRazonSocial = parrafoEmpresa.createRun();
        runRazonSocial.setText(razonSocial);
        runRazonSocial.setFontFamily("Arial");
        runRazonSocial.setFontSize(14);

        XWPFParagraph linea = doc.createParagraph();
        XWPFRun runLinea = linea.createRun();
        runLinea.setText(" ");
        linea.setBorderBottom(Borders.SINGLE);
        linea.setBorderBottom(Borders.SINGLE);
        linea.setBorderBottom(Borders.SINGLE);

    }

    public void reemplazarTextoEnPlantilla(XWPFDocument doc, Map<String, String>datos) {

    }

    public void reemplazarTextoENParrafo(XWPFParagraph parrafo, Map<String, String>datos) {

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

            XWPFRun ejemplo = runs.get(0);
            nuevoRun.setFontSize(ejemplo.getFontSize());
            nuevoRun.setFontFamily(ejemplo.getFontFamily());
            nuevoRun.setBold(ejemplo.isBold());
        }

    }

    public ByteArrayOutputStream generarConPlantilla(int idDetalleXML) throws Exception {

        Map<String, Object> detalleXML = detallesXMLRepository.obtenerDetalleXML(idDetalleXML);
        int idDatoCFDIXML = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        Map<String, Object> datoCFDI = datosCFDIXMLRepository.obtenerCFDI(idDatoCFDIXML);

        XWPFDocument doc = new XWPFDocument();
        String rutaLogo = "src\\main\\resources\\images\\logo_fch_soluciones.png";
        String razonSocialConRegimenSocietario = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
        String razonSocialONombre = String.valueOf(datoCFDI.get("razon_social"));
        if (razonSocialONombre == null) {
            razonSocialONombre = String.valueOf(datoCFDI.get("nombre_completo"));
        }
        String formaDePago = catalogoFormaPagoRepository.obtenerFormasPago(Integer.valueOf((String) datoCFDI.get("forma_pago")));
        String metodoPago = String.valueOf(datoCFDI.get("metodo_pago"));
        if (metodoPago.equals("PUE")) {
            metodoPago = "PUE – Pago en una sola Exhibición";
        } else {
            metodoPago = "PPD – Pago en Parcialidades o diferido";
        }
        Map<String, String> datos = new HashMap<>();
        datos.put("{{razonSocialRegimenSocietario}}", razonSocialConRegimenSocietario);
        datos.put("{{emisor}}", razonSocialONombre);
        datos.put("{{rfcEmisor}}", String.valueOf(datoCFDI.get("RFC_emisor")));
        datos.put("{{UUID}}", String.valueOf(datoCFDI.get("id_catalogo_cfdi")));
        datos.put("{{fechaEmision}}", String.valueOf(datoCFDI.get("fecha_emision")));
        datos.put("{{codigoPostal}}", "PlaceHolder CP");
        datos.put("{{regimenFiscal}}", "PlaceHolder regimenFiscal");
        datos.put("{{serieFolio}}", datoCFDI.get("serie") + "-" + datoCFDI.get("folio"));
        datos.put("{{formaDePago}}", formaDePago);
        datos.put("{{metodoDePago}}", metodoPago);
        datos.put("{{moneda}}", String.valueOf(datoCFDI.get("id_moneda")));
        datos.put("{{razonSocial}}", String.valueOf(datoCFDI.get("receptor_nombre")));
        datos.put("{{rfcReceptor}}", String.valueOf(datoCFDI.get("receptor_rfc")));
        datos.put("{{domicilioEmpresaActual}}", String.valueOf(datoCFDI.get("domicilio_fiscal")));
        datos.put("{{UsoCFDI}}", String.valueOf(datoCFDI.get("uso_cfdi")));

        doc.write(new FileOutputStream("prueba.docx"));
        return null;
    }

}