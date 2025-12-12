package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoUsoCFDIRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.http.MediaType;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Getter
@Setter
@Component
public class ArchivosDetallesXML {
    private final DetallesXMLRepository detallesXMLRepository;
    private final DatosCFDIXMLRepository datosCFDIXMLRepository;
    private final EmpresaRepository empresaRepository;
    private final CatalogoFormaPagoRepository catalogoFormaPagoRepository;
    private final TipoRegimenRepository tipoRegimenRepository;
    private final DomicilioRepository domicilioRepository;
    private final ArchivoRepository archivoRepository;
    private final CatalogoUsoCFDIRepository catalogoUsoCFDIRepository;
    private final SpringTemplateEngine templateEngine;
    java.util.logging.Logger logger = Logger.getLogger(ArchivosDetallesXML.class.getName());

    private static final int MAX_FILAS_POR_HOJA = 100;  //todo cambiar a 500
    private static final int MAX_HOJAS_POR_ARCHIVO = 10;
    private static final int MAX_REGISTROS_POR_ARCHIVO = MAX_FILAS_POR_HOJA * MAX_HOJAS_POR_ARCHIVO;


    @Autowired
    public ArchivosDetallesXML(DetallesXMLRepository detallesXMLRepository, DatosCFDIXMLRepository datosCFDIXMLRepository,
                               EmpresaRepository empresaRepository, CatalogoFormaPagoRepository catalogoFormaPagoRepository,
                               TipoRegimenRepository tipoRegimenRepository, DomicilioRepository domicilioRepository,
                               ArchivoRepository archivoRepository, CatalogoUsoCFDIRepository catalogoUsoCFDIRepository,
                               SpringTemplateEngine templateEngine) {
        this.detallesXMLRepository = detallesXMLRepository;
        this.datosCFDIXMLRepository = datosCFDIXMLRepository;
        this.empresaRepository = empresaRepository;
        this.catalogoFormaPagoRepository = catalogoFormaPagoRepository;
        this.tipoRegimenRepository = tipoRegimenRepository;
        this.domicilioRepository = domicilioRepository;
        this.archivoRepository = archivoRepository;
        this.catalogoUsoCFDIRepository = catalogoUsoCFDIRepository;
        this.templateEngine = templateEngine;
    }

    /**
     * Metodo el cual se manda a llamar la generación de archivos de detalles XML para exportarlos en uno o varios archivos .xlsx
     * Establece límites por filas y hojas para generar uno o más archivos de manera ordenada y eficiente
     * @param detallesXML Lista de Maps con los detalles de los XML que se desean exportar
     * @return retorna una lista de ByteArrayInputStream con los archivos generados, siendo uno o más para posteriormente ser descargados
     * de manera individual o en un zip
     */
    public List<ByteArrayInputStream> exportarDetallesXMLPorLotes(List<Map<String, Object>> detallesXML) {
        List<ByteArrayInputStream> archivos = new ArrayList<>();

        int totalRegistros = detallesXML.size();
        int totalArchivos = (int) Math.ceil((double) totalRegistros / MAX_REGISTROS_POR_ARCHIVO);

        for (int archivoIndex = 0; archivoIndex < totalArchivos; archivoIndex++) {
            int inicioArchivo = archivoIndex * MAX_REGISTROS_POR_ARCHIVO;
            int finArchivo = Math.min(inicioArchivo + MAX_REGISTROS_POR_ARCHIVO, totalRegistros);
            List<Map<String, Object>> registrosArchivo = detallesXML.subList(inicioArchivo, finArchivo);
            archivos.add(exportarDetallesXML(registrosArchivo, MAX_FILAS_POR_HOJA));

        }
        return archivos;
    }

    /**
     * Metodo encargado de generar un archivo de excel con los detalles de los XML para su exportacion.
     * Recibe la lista de detalles de los XML y la cantidad de filas por hoja para generar los archivos
     * @param detallesXML Lista de Maps con los detalles de los XML que se desean exportar
     * @param filasPorHoja Cantidad de filas por hoja con los que se va a generar el archivo
     * @return retorna un ByteArrayInputStream con el archivo generado
     */
    public ByteArrayInputStream exportarDetallesXML(List<Map<String, Object>> detallesXML, int filasPorHoja) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            int totalFilas = detallesXML.size();
            int totalHojas = (int) Math.ceil((double) totalFilas / filasPorHoja);

            for (int hojaIndex = 0; hojaIndex < totalHojas; hojaIndex++) {
                int inicio = hojaIndex * filasPorHoja;
                int fin = Math.min(inicio + filasPorHoja, totalFilas);

                XSSFSheet hoja = workbook.createSheet("XML-" + (hojaIndex + 1));
                DataFormat formato = workbook.createDataFormat();

                XSSFFont fuenteCabecera = workbook.createFont();
                fuenteCabecera.setBold(true);
                fuenteCabecera.setColor(Font.COLOR_NORMAL);
                fuenteCabecera.setFontName(FUENTE_ARIAL);
                fuenteCabecera.setFontHeightInPoints((short) 8);

                XSSFFont fuenteCuerpo = workbook.createFont();
                fuenteCuerpo.setBold(false);
                fuenteCuerpo.setColor(Font.COLOR_NORMAL);
                fuenteCuerpo.setFontName(FUENTE_ARIAL);
                fuenteCuerpo.setFontHeightInPoints((short) 9);

                XSSFFont fuentePadre = workbook.createFont();
                fuentePadre.setBold(true);
                fuentePadre.setColor(Font.COLOR_NORMAL);
                fuentePadre.setFontName(FUENTE_ARIAL);
                fuentePadre.setFontHeightInPoints((short) 9);

                XSSFCellStyle estiloCabecera = crearEstiloCabecera(workbook, fuenteCabecera, false);
                XSSFCellStyle estiloIndice = crearEstiloCabecera(workbook, fuenteCabecera, true);
                XSSFCellStyle estiloIndicePadre = crearEstiloIndicePadre(workbook, fuentePadre, 0);
                XSSFCellStyle estiloIndicePadreAdjustText = crearEstiloIndicePadre(workbook, fuentePadre, 1);
                XSSFCellStyle estiloIndicePadreAjusteIzquierda = crearEstiloIndicePadre(workbook, fuentePadre, 2);
                XSSFCellStyle estiloCuerpo = crearEstiloCuerpo(workbook, fuenteCuerpo, false);
                XSSFCellStyle estiloCuerpoAjusteIzquierda = crearEstiloCuerpo(workbook, fuenteCuerpo, true);
                XSSFCellStyle estiloDecimal = crearEstiloDecimal(workbook, estiloCuerpo, formato);
                XSSFCellStyle estiloDecimalPadre = crearEstiloDecimal(workbook, estiloIndicePadre, formato);

                aplicarCabecera(hoja, HEADER_EXPORTACION_XML, estiloCabecera);
                hoja.createFreezePane(1, 2);

                int indiceFila = 2;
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

                    String blank = "-";
                    if (esProducto) {
                        fila.setHeightInPoints(12);
                        setCell(fila, columna++, indiceMostrar, estiloIndice);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_PRODUCTO), estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO), estiloCuerpoAjusteIzquierda);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_MONEDA), estiloCuerpo);
                        setCell(fila, columna++, blank, estiloCuerpo);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_LOCAL), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR), estiloDecimal);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_LOCAL), estiloDecimal);
                        setCell(fila, columna, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimal);
                    } else {
                        fila.setHeightInPoints(24);
                        setCell(fila, columna++, indiceMostrar, estiloIndice);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_ESTATUS_XML), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_DESCARTADO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_ADVERTENCIAS), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FECHA_EMISION), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FECHA_TIMBRADO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SERIE_FOLIO), estiloIndicePadreAdjustText);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_UUID), estiloIndicePadreAdjustText);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_EMISOR_RFC), estiloIndicePadreAjusteIzquierda);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_TIPO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_USO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_METODO_PAGO), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_FORMA_PAGO), estiloIndicePadre);
                        setCell(fila, columna++, blank, estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_CENTRO_COSTO), estiloIndicePadreAjusteIzquierda);
                        setCell(fila, columna++, blank, estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_MONEDA), estiloIndicePadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_CAMBIO), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_SUBTOTAL), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_DESCUENTO), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_LOCAL), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR), estiloDecimalPadre);
                        setCell(fila, columna++, detalle.get(EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_LOCAL), estiloDecimalPadre);
                        setCell(fila, columna, detalle.get(EXPORTACIONDETALLESXML_TOTAL), estiloDecimalPadre);
                    }
                }
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            logger.log(Level.SEVERE, MENSAJE_ERROR_ERROR_GENERAR_ARCHIVO, e.getMessage());
            return null;
        }
    }

    /**
     *Metodo el cual genera el reporte de incidencias de XML en formato Excel a partir de la lista de incidencias obtenidas
     * @param incidenciasData es el mapa que contiene los datos de las incidencias obtenidas gracias a la lecutra de los xml marcados con "advertencias"
     * @return retorna el reporte de incidencias en formato Excel
     */
    public ByteArrayInputStream generarReporteIncidenciasExcel(Map<String, Object> incidenciasData) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            List<Map<String, String>> incidencias =  (List<Map<String, String>>) incidenciasData.get(CADENA_INCIDENCIA);
            Set<String> archivosUnicos =(Set<String>) incidenciasData.get(CADENA_ARCHIVO);

            boolean unArchivo = archivosUnicos != null && archivosUnicos.size() == 1;

            XSSFFont fontNormal = workbook.createFont();
            fontNormal.setBold(false);
            XSSFFont fontBold = workbook.createFont();
            fontBold.setBold(true);

            XSSFColor headerTableColor = new XSSFColor(new byte[]{(byte) 132, (byte) 151, (byte) 176}, null);
            XSSFCellStyle styleHeaderTable = generarHeaderTableStyle(workbook, fontBold, headerTableColor);
            XSSFCellStyle styleNumeracion = generarNumeracionStyle(workbook, fontBold, headerTableColor);
            XSSFCellStyle styleIncidencias = generarIncidenciasStyle(workbook);


            llenarHojasPaginadas(
                    workbook, incidencias, incidenciasData,
                    fontNormal, fontBold, unArchivo,
                    styleHeaderTable, styleNumeracion, styleIncidencias
            );
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            logger.log(Level.SEVERE,
                    String.format("Error generating incidence Excel report: %s", e.getMessage()));
            return null;
        }
    }

    private int crearCabeceraDeHoja(XSSFSheet sheet, XSSFWorkbook workbook, Map<String, Object> incidenciasData,
                                    XSSFFont fontNormal, XSSFFont fontBold, boolean unArchivo) {

        XSSFCellStyle styleHeader = workbook.createCellStyle();
        styleHeader.setFont(fontBold);
        styleHeader.setAlignment(HorizontalAlignment.LEFT);
        XSSFCellStyle styleContent = workbook.createCellStyle();
        styleContent.setAlignment(HorizontalAlignment.LEFT);

        String nombreEmpresa = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
        String fechaDescarga = Utilities.convertirFecha(String.valueOf(LocalDate.now()));
        String fileNameForReport = unArchivo ? ((Set<String>) incidenciasData.get(CADENA_ARCHIVO)).iterator().next() : null;

        int rowNum = 0;

        Row rowFecha = sheet.createRow(rowNum++);
        XSSFCell celdaFecha = (XSSFCell) rowFecha.createCell(0);
        XSSFRichTextString rsFecha = new XSSFRichTextString();
        rsFecha.append("Fecha de Descarga: ", fontBold);
        rsFecha.append(fechaDescarga, fontNormal);
        celdaFecha.setCellValue(rsFecha);
        celdaFecha.setCellStyle(styleHeader);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));


        Row rowEmpresa = sheet.createRow(rowNum++);
        XSSFCell celdaEmpresa = (XSSFCell) rowEmpresa.createCell(0);
        XSSFRichTextString rsEmpresa = new XSSFRichTextString();
        rsEmpresa.append("Empresa: ", fontBold);
        rsEmpresa.append(nombreEmpresa, fontNormal);
        celdaEmpresa.setCellValue(rsEmpresa);
        celdaEmpresa.setCellStyle(styleHeader);
        sheet.addMergedRegion(new CellRangeAddress(rowNum-1, rowNum-1, 0, 7));

        Row rowEjercicioPeriodo = sheet.createRow(rowNum++);
        XSSFCell celdaEjercicioPeriodo = (XSSFCell) rowEjercicioPeriodo.createCell(0);
        XSSFRichTextString rsEjercicioPeriodo = new XSSFRichTextString();
        rsEjercicioPeriodo.append("Ejercicio-Periodo: ", fontBold);
        rsEjercicioPeriodo.append(incidenciasData.get("ejercicio") + "-" +
                incidenciasData.get("periodo"), fontNormal);
        celdaEjercicioPeriodo.setCellValue(rsEjercicioPeriodo);
        celdaEjercicioPeriodo.setCellStyle(styleHeader);
        sheet.addMergedRegion(new CellRangeAddress(rowNum-1, rowNum-1, 0, 7));

        if (unArchivo) {
            Row rowArchivo = sheet.createRow(rowNum++);
            XSSFCell celdaArchivo = (XSSFCell) rowArchivo.createCell(0);
            XSSFRichTextString rsArchivo = new XSSFRichTextString();
            rsArchivo.append("Archivo: ", fontBold);
            rsArchivo.append(fileNameForReport, fontNormal);
            celdaArchivo.setCellValue(rsArchivo);
            celdaArchivo.setCellStyle(styleHeader);
            sheet.addMergedRegion(new CellRangeAddress(rowNum-1, rowNum-1, 0, 7));
        }

        Row rowLegend = sheet.createRow(rowNum++);
        XSSFCell legendCell = (XSSFCell) rowLegend.createCell(0);
        XSSFRichTextString rsLeyenda = new XSSFRichTextString();
        rsLeyenda.append("A continuación, se detallan los ", fontNormal);
        rsLeyenda.append("errores ", fontBold);
        rsLeyenda.append("o ", fontNormal);
        rsLeyenda.append("inconsistencias ", fontBold);
        rsLeyenda.append("en los archivos cargados. ", fontNormal);
        legendCell.setCellValue(rsLeyenda);
        legendCell.setCellStyle(styleContent);
        sheet.addMergedRegion(new CellRangeAddress(rowNum-1, rowNum-1, 0, 7));

        Row headerRow = sheet.createRow(rowNum);
        XSSFColor headerTableColor = new XSSFColor(new byte[]{(byte) 132, (byte) 151, (byte) 176}, null);
        XSSFCellStyle styleNumeracion = generarNumeracionStyle(workbook, fontBold, headerTableColor);
        XSSFCellStyle styleHeaderTable = generarHeaderTableStyle(workbook, fontBold, headerTableColor);

        if (unArchivo) {
            setCell(headerRow, 0, "#", styleNumeracion);
            setCell(headerRow, 1, "Tipo de Error", styleHeaderTable);

        } else {
            setCell(headerRow, 0, "#", styleNumeracion);
            setCell(headerRow, 1, "Archivo", styleHeaderTable);
            setCell(headerRow, 2, "Tipo de Error", styleHeaderTable);
        }
        sheet.setColumnWidth(0, 4 * 256);
        if (unArchivo) {
            sheet.setColumnWidth(1, 160 * 256);
        } else {
            sheet.setColumnWidth(1, 80 * 256);
            sheet.setColumnWidth(2, 80 * 256);
        }
        return rowNum + 1;
    }

    private void llenarHojasPaginadas(XSSFWorkbook workbook, List<Map<String, String>> incidencias,
                                      Map<String, Object> incidenciasData, XSSFFont fontNormal,
                                      XSSFFont fontBold, boolean unArchivo,
                                      XSSFCellStyle styleHeaderTable, XSSFCellStyle styleNumeracion,
                                      XSSFCellStyle styleIncidencias) {

        int totalIncidencias = incidencias.size();
        int sheetNum = 1;
        XSSFSheet currentSheet = null;
        int rowNum = 0;
        int incidenceIndex = 1;
        for (int i = 0; i < totalIncidencias; i++) {
            if (i % MAX_FILAS_POR_HOJA == 0) {
                currentSheet = workbook.createSheet("XML-" + sheetNum);
                sheetNum++;
                rowNum = crearCabeceraDeHoja(
                        currentSheet, workbook, incidenciasData,
                        fontNormal, fontBold, unArchivo
                );
                incidenceIndex = 1;
            }
            Map<String, String> incidenciaMap = incidencias.get(i);
            Row dataRow = currentSheet.createRow(rowNum++);

            String archivo = incidenciaMap.get(CADENA_ARCHIVO);
            String incidencia = incidenciaMap.get(CADENA_INCIDENCIA);
            if (incidencia.startsWith(", ")) {
                incidencia = incidencia.replaceFirst(",\\s*", "");
            }
            incidencia = Character.toUpperCase(incidencia.charAt(0)) + incidencia.substring(1);
            XSSFRichTextString richTextIncidencia = createRichTextIncidencia(incidencia, fontNormal, fontBold);

            if (unArchivo) {
                setCell(dataRow, 0, String.valueOf(incidenceIndex++), styleNumeracion);
                XSSFCell incidenciaCell = (XSSFCell) dataRow.createCell(1);
                incidenciaCell.setCellValue(richTextIncidencia);
                incidenciaCell.setCellStyle(styleIncidencias);
            } else {
                setCell(dataRow, 0, String.valueOf(incidenceIndex++), styleNumeracion);
                setCell(dataRow, 1, archivo, styleIncidencias);
                XSSFCell incidenciaCellVarios = (XSSFCell) dataRow.createCell(2);
                incidenciaCellVarios.setCellValue(richTextIncidencia);
                incidenciaCellVarios.setCellStyle(styleIncidencias);
            }
        }
    }

    /**
     * Genera el reporte. Si son > 5000 registros (10 hojas), genera un ZIP con múltiples Excels.
     */
    public Map<String, Object> generarTipoReporteIncidenciasExcel(Map<String, Object> incidenciasData) {
        try {
            List<Map<String, String>> todasLasIncidencias = (List<Map<String, String>>) incidenciasData.get(CADENA_INCIDENCIA);

            int totalRegistros = todasLasIncidencias.size();
            if (totalRegistros <= MAX_REGISTROS_POR_ARCHIVO) {
                byte[] excelBytes = generarBytesDeUnExcel(todasLasIncidencias, incidenciasData);
                return Map.of(
                        "stream", new ByteArrayInputStream(excelBytes),
                        "fileName", NOMBRE_ARCHIVO_REPORTE_INCIDENCIAS + EXTENSION_XLSX,
                        "contentType", MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                );
            }

            else {
                List<byte[]> listaDeArchivosExcel = new ArrayList<>();

                for (int i = 0; i < totalRegistros; i += MAX_REGISTROS_POR_ARCHIVO) {
                    int fin = Math.min(i + MAX_REGISTROS_POR_ARCHIVO, totalRegistros);
                    List<Map<String, String>> subLista = todasLasIncidencias.subList(i, fin);
                    byte[] archivoBytes = generarBytesDeUnExcel(subLista, incidenciasData);
                    listaDeArchivosExcel.add(archivoBytes);
                }

                String anio = incidenciasData.get("ejercicio").toString();
                String mes = incidenciasData.get("periodo").toString();
                ByteArrayInputStream zipStream = empaquetarEnZip(listaDeArchivosExcel, anio, mes);
                return Map.of(
                        "stream", zipStream,
                        "fileName", NOMBRE_ARCHIVO_REPORTE_INCIDENCIAS + EXTENSION_ZIP,
                        "contentType", MediaType.parseMediaType("application/zip")
                );
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al generar reporte: " + e.getMessage(), e);
            return null;
        }
    }


    private byte[] generarBytesDeUnExcel(List<Map<String, String>> incidencias, Map<String, Object> incidenciasData) throws IOException {

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Set<String> archivosUnicos = (Set<String>) incidenciasData.get(CADENA_ARCHIVO);
            boolean unArchivo = archivosUnicos != null && archivosUnicos.size() == 1;

            XSSFFont fontNormal = workbook.createFont();
            fontNormal.setBold(false);
            XSSFFont fontBold = workbook.createFont();
            fontBold.setBold(true);

            XSSFColor headerTableColor = new XSSFColor(new byte[]{(byte) 132, (byte) 151, (byte) 176}, null);
            XSSFCellStyle styleHeaderTable = generarHeaderTableStyle(workbook, fontBold, headerTableColor);
            XSSFCellStyle styleNumeracion = generarNumeracionStyle(workbook, fontBold, headerTableColor);
            XSSFCellStyle styleIncidencias = generarIncidenciasStyle(workbook);
            llenarHojasPaginadas(
                    workbook, incidencias, incidenciasData,
                    fontNormal, fontBold, unArchivo,
                    styleHeaderTable, styleNumeracion, styleIncidencias
            );

            workbook.write(out);
            return out.toByteArray();
        }
    }


    private ByteArrayInputStream empaquetarEnZip(List<byte[]> archivosExcel, String anio, String mes) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (int i = 0; i < archivosExcel.size(); i++) {
                ZipEntry entry = new ZipEntry("IncidenciasXML_" + mes + "-" + anio + "_" + (i + 1) + ".xlsx");
                zos.putNextEntry(entry);
                zos.write(archivosExcel.get(i));
                zos.closeEntry();
            }
            zos.finish();

        }
        return new ByteArrayInputStream(baos.toByteArray());
    }


    /**
     * Metodo el cual se encarga de llenar las celdas con la información de las incidencias
     * @param incidencias Lista que contiene la información de las incidencias formateadas en un Map
     * @param sheet Hoja en la cual se llenan las celdas
     * @param fontNormal la fuente normal que se utiliza en el documento
     * @param fontBold la fuente en negrita que se utiliza en el documento
     * @param unArchivo booleano que indica si se esta generando el reporte para un solo archivo o varios
     * @param workbook Libro en el cual se llenan las celdas
     */
    private void llenarCeldasIncidencias(List<Map<String, String>> incidencias, XSSFSheet sheet,
                                         XSSFFont fontNormal, XSSFFont fontBold, boolean unArchivo,
                                         Workbook workbook) {
        int incidenceIndex = 1;
        int rowNum;
        rowNum = unArchivo ? 6 :5;
        XSSFColor headerTableColor = new XSSFColor(new byte[]{(byte) 132, (byte) 151, (byte) 176}, null);
        XSSFCellStyle styleHeaderTable = generarHeaderTableStyle((XSSFWorkbook) workbook, fontBold, headerTableColor);
        XSSFCellStyle styleIncidencias = generarIncidenciasStyle((XSSFWorkbook) workbook);
        for (Map<String, String> incidenciaMap : incidencias) {
            Row dataRow = sheet.createRow(rowNum++);
            String archivo = incidenciaMap.get(CADENA_ARCHIVO);
            String incidencia = incidenciaMap.get(CADENA_INCIDENCIA);
            if (incidencia.startsWith(", ")) {
                incidencia = incidencia.replaceFirst(",\\s*", "");
            }
            incidencia = Character.toUpperCase(incidencia.charAt(0)) + incidencia.substring(1);

            XSSFRichTextString richTextIncidencia = createRichTextIncidencia(incidencia, fontNormal, fontBold);

            if (unArchivo) {
                setCell(dataRow, 0, String.valueOf(incidenceIndex++), styleHeaderTable);
                XSSFCell incidenciaCell = (XSSFCell) dataRow.createCell(1);
                incidenciaCell.setCellValue(richTextIncidencia);
                incidenciaCell.setCellStyle(styleIncidencias);
            } else {
                setCell(dataRow, 0, String.valueOf(incidenceIndex++), styleHeaderTable);
                setCell(dataRow, 1, archivo, styleIncidencias);
                XSSFCell incidenciaCellVarios = (XSSFCell) dataRow.createCell(2);
                incidenciaCellVarios.setCellValue(richTextIncidencia);
                incidenciaCellVarios.setCellStyle(styleIncidencias);
            }
        }
    }

    /**
     * Metodo el cual se encarga de crear un objeto de tipo XSSFRichTextString con el texto de la incidencia
     * @param incidenciaText el texto de la incidencia que se va a formatear
     * @param fontNormal el estilo de la fuente normal que se utiliza en el documento
     * @param fontBold el estilo de la fuente en negrita que se utiliza en el documento
     * @return retorna un objeto de tipo XSSFRichTextString con el texto de la incidencia para aplicarlo en la celda
     */
    private XSSFRichTextString createRichTextIncidencia(String incidenciaText, XSSFFont fontNormal, XSSFFont fontBold) {
        XSSFRichTextString richString = new XSSFRichTextString();
        // Regex to find text inside <strong> tags and text outside
        Pattern pattern = Pattern.compile("<Strong>(.*?)</Strong>|([^<]+)");
        Matcher matcher = pattern.matcher(incidenciaText);

        while (matcher.find()) {
            if (matcher.group(1) != null) { // Text inside <strong> tags (group 1)
                richString.append(matcher.group(1), fontBold);
            } else if (matcher.group(2) != null) { // Text outside <strong> tags (group 2)
                richString.append(matcher.group(2), fontNormal);
            }
        }
        return richString;
    }

    /**
     * Metodo el cual se encarga de generar el reporte de incidencias en formato TXT
     * @param incidenciasData es el mapa que contiene los datos de las incidencias
     * @return retorna un ByteArrayInputStream con el contenido del reporte de las incidencias en formato TXT
     */
    public ByteArrayInputStream generarReporteIncidenciasTXT(Map<String, Object> incidenciasData) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            StringBuilder sb = new StringBuilder();

            List<Map<String, String>> incidencias =
                    (List<Map<String, String>>) incidenciasData.get(CADENA_INCIDENCIA);

            Set<String> archivosUnicos =
                    (Set<String>) incidenciasData.get(CADENA_ARCHIVO);

            String nombreEmpresa = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
            String fechaDescarga = Utilities.convertirFecha(String.valueOf(LocalDate.now()));
            boolean unArchivo = archivosUnicos != null && archivosUnicos.size() == 1;
            String nombreArchivo = unArchivo ? archivosUnicos.iterator().next() : null;

            sb.append("Fecha de Descarga: ").append(fechaDescarga).append("\n");
            sb.append(unArchivo ? "Empresa: " : "Nombre de la Empresa: ").append(nombreEmpresa).append("\n");
            sb.append("Ejercicio-Periodo: ").append(incidenciasData.get("ejercicio")).append("-").append(incidenciasData.get("periodo")).append("\n");

            if (unArchivo) sb.append("Archivo: ").append(nombreArchivo).append("\n");

            sb.append("\n");
            sb.append("A continuación, se detallan los errores o inconsistencias encontradas en ");
            sb.append(unArchivo ? "el archivo cargado." : "los archivos cargados.").append("\n");

            if (!unArchivo) sb.append("Por favor, revise cada punto y asegúrese de que los archivos sean del tipo y formato adecuados.").append("\n");

            sb.append("\n");
            if (incidencias != null && !incidencias.isEmpty()) armarIncidenciasTxt(incidencias, sb, unArchivo);

            out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            return new ByteArrayInputStream(out.toByteArray());

        } catch (Exception e) {
            logger.log(Level.SEVERE, String.format("Error al generar el reporte: %s", e.getMessage()));
            return null;
        }
    }

    /**
     * Metodo el cual se encarga de armar el texto del reporte de incidencias para el formato en TXT
     * @param incidencias es la lista de incidencias que tendrá el reporte
     * @param sb es el StringBuilder que contendrá el texto del reporte
     * @param unArchivo indica si el reporte estará hecho para un solo archivo o para varios
     */
    private static void armarIncidenciasTxt(List<Map<String, String>> incidencias, StringBuilder sb, boolean unArchivo) {
        int incidenceIndex = 1;
        for (Map<String, String> incidenciaMap : incidencias) {
            String archivo = incidenciaMap.get(CADENA_ARCHIVO);
            String rawIncidencia = incidenciaMap.get(CADENA_INCIDENCIA);

            if (rawIncidencia.startsWith(", ")) rawIncidencia = rawIncidencia.replaceFirst(",\\s*", "");
            if (!rawIncidencia.isEmpty()) rawIncidencia = Character.toUpperCase(rawIncidencia.charAt(0)) + rawIncidencia.substring(1);

            rawIncidencia = rawIncidencia.replaceAll("<Strong>(.*?)</Strong>", "$1");
            sb.append(incidenceIndex++).append(") ");

            if (unArchivo) {
                sb.append(rawIncidencia).append("\n");
            } else {
                sb.append("El archivo ").append(archivo).append(" ").append(rawIncidencia).append("\n");
            }
        }
    }

    /**
     * Metodo el cual se encarga de generar las celdas de cabecera para la exportacion de los detalles XML
     *
     * @param hoja           es la hoja en la cual se van a crear las celdas
     * @param columnas       es el array con el nombre de las columnas de la cabecera
     * @param estiloCabecera es el estilo de las celdas de la cabecera
     */
    private static void aplicarCabecera(XSSFSheet hoja, String[] columnas, XSSFCellStyle estiloCabecera) {
        Row cabecera = hoja.createRow(0);
        Row filasImpuestos = hoja.createRow(1);

        // Anchos de columna, ajustados para que coincidan con la estructura final
        List<Integer> anchoColumnas = new ArrayList<>(List.of(
                4, 13, 12, 11, 11, 11, 15, 29, 27, 5, 4, 6, 6, 31, 14, 12, 7, 9, 10, 10, 13, 13, 13, 13, 13, 13, 13, 10, 13, 10
        ));
        cabecera.setHeightInPoints(13);
        filasImpuestos.setHeightInPoints(23);
        for (int i = 0; i < columnas.length; i++) {
            Cell cell = cabecera.createCell(i);
            cell.setCellStyle(estiloCabecera);
            hoja.setColumnWidth(i, anchoColumnas.get(i) * 256);
        }

        for (int i = 0; i < columnas.length; i++) {
            Cell cell = filasImpuestos.createCell(i);
            cell.setCellStyle(estiloCabecera);
        }

        for (int i = 0; i < 20; i++) {
            hoja.addMergedRegion(new CellRangeAddress(0, 1, i, i));
            cabecera.getCell(i).setCellValue(columnas[i]);
            hoja.autoSizeColumn(i);
        }

        hoja.addMergedRegion(new CellRangeAddress(0, 0, 20, 22));
        cabecera.getCell(20).setCellValue(columnas[20]);
        filasImpuestos.getCell(20).setCellValue(columnas[22]); // IVA
        filasImpuestos.getCell(21).setCellValue(columnas[23]); // IEPS
        filasImpuestos.getCell(22).setCellValue(columnas[24]); // Imp.Tras.Local

        hoja.addMergedRegion(new CellRangeAddress(0, 0, 23, 26));
        cabecera.getCell(23).setCellValue(columnas[21]);
        filasImpuestos.getCell(23).setCellValue(columnas[25]); // IVA
        filasImpuestos.getCell(24).setCellValue(columnas[26]); // ISR
        filasImpuestos.getCell(25).setCellValue(columnas[27]); // IEPS
        filasImpuestos.getCell(26).setCellValue(columnas[28]); // Imp.Ret.Local

        hoja.addMergedRegion(new CellRangeAddress(0, 1, 27, 27));
        cabecera.getCell(27).setCellValue(columnas[29]);

        for (int i = 28; i < columnas.length; i++) {
            hoja.setColumnWidth(i, 0);
        }
    }


    /**
     * Metodo el cual se encarga de crear las celdas para la exportacion de los detalles XML
     * @param row es la fila en la cual se van a crear las celdas
     * @param col es la columna en la cual se van a crear las celdas
     * @param value es el valor que obtendrá la celda
     * @param style es el estilo que se le aplicará a la celda
     */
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
            cell.setCellValue(Utilities.convertirFecha(value.toString())); // o aplica formato si quieres
        } else {
            cell.setCellValue(value != null ? value.toString() : "-");
        }
        cell.setCellStyle(style);
    }


    /**
     * Metodo con el cual se consulta, se lee y se mappea el CFDI en formato XML para poder exportarlo
     * y generar la representación
     * @param idDatoCFDIXML el ID del xml del cual se desea mappear sus datos
     * @return retorna el CFDI en formato XML
     * @throws IOException tira una IOException en caso de que algo relacionado con la lectura del CFDI salga mal
     */
    public CFDI obtenerDatosCDFDI(int idDatoCFDIXML) throws IOException {
        XmlMapper mapeoDeXML = new XmlMapper();
        //int idDatoCFDIXML = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);

        String idCatalogoCFDI = datosCFDIXMLRepository.obtenerIdCatalogoCFDI(idDatoCFDIXML);
        idCatalogoCFDI = idCatalogoCFDI + ".xml";
        Integer idArchivo =archivoRepository.archivoExistente(idCatalogoCFDI);

        if(idArchivo == null){
            logger.log(Level.SEVERE, "No se encontró el archivo: {0}",  idCatalogoCFDI);
            throw new FileNotFoundException("No se encontró el archivo: " + idCatalogoCFDI);
        }

        String rutaXML = archivoRepository.obtenerRutaArchivo(idArchivo);
        File file = new File(rutaXML);
        InputStream fileRead = new FileInputStream(file);
        CFDI cfdi = mapeoDeXML.readValue(fileRead, CFDI.class);

        if(cfdi == null){
            logger.log(Level.SEVERE, "No se encontró el archivo: {0}", idCatalogoCFDI);
            throw new FileNotFoundException("No se encontro el archivo: " + idCatalogoCFDI);
        }

        return cfdi;
    }

    //GENERACION DE ESTILOS PARA EL EXCEL
    @NotNull
    private static XSSFCellStyle generarIncidenciasStyle(XSSFWorkbook workbook) {
        XSSFCellStyle styleIncidencias = workbook.createCellStyle();
        styleIncidencias.setAlignment(HorizontalAlignment.LEFT);
        byte[] rgb = new byte[]{(byte) 255, (byte) 255, (byte) 255}; // R, G, B
        XSSFColor colorDefault = new XSSFColor(rgb, null);
        styleIncidencias.setFillForegroundColor(colorDefault);
        styleIncidencias.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleIncidencias.setBorderBottom(BorderStyle.THIN);
        styleIncidencias.setBorderTop(BorderStyle.THIN);
        styleIncidencias.setBorderLeft(BorderStyle.THIN);
        styleIncidencias.setBorderRight(BorderStyle.THIN);
        styleIncidencias.setWrapText(true);
        return styleIncidencias;
    }

    @NotNull
    private static XSSFCellStyle generarNumeracionStyle(XSSFWorkbook workbook, XSSFFont fontBold, XSSFColor headerTableColor) {
        XSSFCellStyle styleNumeracion = workbook.createCellStyle();
        styleNumeracion.setFont(fontBold);
        styleNumeracion.setAlignment(HorizontalAlignment.RIGHT);
        styleNumeracion.setFillForegroundColor(headerTableColor);
        styleNumeracion.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleNumeracion.setBorderBottom(BorderStyle.THIN);
        styleNumeracion.setBorderTop(BorderStyle.THIN);
        styleNumeracion.setBorderLeft(BorderStyle.THIN);
        styleNumeracion.setBorderRight(BorderStyle.THIN);
        styleNumeracion.setWrapText(true);
        return styleNumeracion;
    }

    @NotNull
    private static XSSFCellStyle generarHeaderTableStyle(XSSFWorkbook workbook, XSSFFont fontBold, XSSFColor headerTableColor) {
        XSSFCellStyle styleHeaderTable = workbook.createCellStyle();
        styleHeaderTable.setFont(fontBold);
        styleHeaderTable.setAlignment(HorizontalAlignment.CENTER);
        styleHeaderTable.setFillForegroundColor(headerTableColor);
        styleHeaderTable.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        styleHeaderTable.setBorderBottom(BorderStyle.THIN);
        styleHeaderTable.setBorderTop(BorderStyle.THIN);
        styleHeaderTable.setBorderLeft(BorderStyle.THIN);
        styleHeaderTable.setBorderRight(BorderStyle.THIN);
        styleHeaderTable.setWrapText(true);
        return styleHeaderTable;
    }

    @NotNull
    private static XSSFCellStyle crearEstiloDecimal(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("\"$\"#,##0.00"));
        return estiloDecimal;
    }


    @NotNull
    private static XSSFCellStyle crearEstiloCuerpo(XSSFWorkbook workbook, XSSFFont fuenteCuerpo, boolean ajusteIzquierda) {
        XSSFCellStyle estiloCuerpo = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 204, (byte) 255, (byte) 255}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estiloCuerpo.setFont(fuenteCuerpo);
        estiloCuerpo.setFillForegroundColor(colorPersonalizado);
        estiloCuerpo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estiloCuerpo.setAlignment(HorizontalAlignment.CENTER);
        if (ajusteIzquierda) {
            estiloCuerpo.setAlignment(HorizontalAlignment.LEFT);
        }
        estiloCuerpo.setVerticalAlignment(VerticalAlignment.CENTER);
        estiloCuerpo.setBorderBottom(BorderStyle.THIN);
        estiloCuerpo.setBorderTop(BorderStyle.THIN);
        estiloCuerpo.setBorderLeft(BorderStyle.THIN);
        estiloCuerpo.setBorderRight(BorderStyle.THIN);
        estiloCuerpo.setWrapText(true);
        return estiloCuerpo;
    }

    @NotNull
    private static XSSFCellStyle crearEstiloCabecera(XSSFWorkbook workbook, XSSFFont fuenteCabecera, boolean esIndice) {
        XSSFCellStyle estiloCabecera = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 132, (byte) 151, (byte) 176}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estiloCabecera.setFillForegroundColor(colorPersonalizado);
        estiloCabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estiloCabecera.setFont(fuenteCabecera);
        estiloCabecera.setAlignment(HorizontalAlignment.CENTER);
        if(esIndice) {
            estiloCabecera.setAlignment(HorizontalAlignment.RIGHT);
        }
        estiloCabecera.setVerticalAlignment(VerticalAlignment.CENTER);
        estiloCabecera.setBorderBottom(BorderStyle.THIN);
        estiloCabecera.setBorderTop(BorderStyle.THIN);
        estiloCabecera.setBorderLeft(BorderStyle.THIN);
        estiloCabecera.setBorderRight(BorderStyle.THIN);
        estiloCabecera.setWrapText(true);
        return estiloCabecera;
    }
    @NotNull
    private static XSSFCellStyle crearEstiloIndicePadre(XSSFWorkbook workbook, XSSFFont fuenteCabecera, int ajuste) {
        XSSFCellStyle estilo = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 51, (byte) 153, (byte) 102}; // R, G, B
        XSSFColor colorPersonalizado = new XSSFColor(rgb, null);
        estilo.setFillForegroundColor(colorPersonalizado);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setFont(fuenteCabecera);
        estilo.setAlignment(HorizontalAlignment.CENTER);
        if (ajuste == 2) {
            estilo.setAlignment(HorizontalAlignment.LEFT);
        }
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);
        if(ajuste == 1){
            estilo.setWrapText(true);
        }
        return estilo;
    }

}