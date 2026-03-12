package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jetbrains.annotations.NotNull;

public class CellStyleUtils {

    private CellStyleUtils(){}

    //GENERACION DE ESTILOS PARA EL EXCEL
    @NotNull
    public static XSSFCellStyle generarIncidenciasStyle(XSSFWorkbook workbook) {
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
    public static XSSFCellStyle generarNumeracionStyle(XSSFWorkbook workbook, XSSFFont fontBold, XSSFColor headerTableColor) {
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
    public static XSSFCellStyle generarHeaderTableStyle(XSSFWorkbook workbook, XSSFFont fontBold, XSSFColor headerTableColor) {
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
    public static XSSFCellStyle crearEstiloDecimal(XSSFWorkbook workbook, XSSFCellStyle estiloCuerpo, DataFormat formato) {
        XSSFCellStyle estiloDecimal = workbook.createCellStyle();
        estiloDecimal.cloneStyleFrom(estiloCuerpo);
        estiloDecimal.setDataFormat(formato.getFormat("\"$\"#,##0.00"));
        return estiloDecimal;
    }


    @NotNull
    public static XSSFCellStyle crearEstiloCuerpo(XSSFWorkbook workbook, XSSFFont fuenteCuerpo, boolean ajusteIzquierda) {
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
    public static XSSFCellStyle crearEstiloCabecera(XSSFWorkbook workbook, XSSFFont fuenteCabecera, boolean esIndice) {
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
    public static XSSFCellStyle crearEstiloIndicePadre(XSSFWorkbook workbook, XSSFFont fuenteCabecera, int ajuste) {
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

    @NotNull
    public static XSSFCellStyle crearEstiloFilaPadreNumero(XSSFWorkbook workbook, XSSFFont fontBold) {
        XSSFCellStyle style = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 255, (byte) 255, (byte) 204};
        XSSFColor color = new XSSFColor(rgb, null);
        style.setFillForegroundColor(color);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(fontBold);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    @NotNull
    public static XSSFCellStyle crearEstiloFilaPadreTexto(XSSFWorkbook workbook, XSSFFont fontBold) {
        XSSFCellStyle style = workbook.createCellStyle();
        byte[] rgb = new byte[]{(byte) 255, (byte) 255, (byte) 204};
        XSSFColor color = new XSSFColor(rgb, null);
        style.setFillForegroundColor(color);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(fontBold);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }

    @NotNull
    public static XSSFCellStyle crearEstiloFilaIncidenciaNumero(XSSFWorkbook workbook, XSSFFont fontBold, XSSFColor headerTableColor) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFont(fontBold);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(headerTableColor);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        return style;
    }
}
