package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.*;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.ArchivoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoUsoCFDIRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.logging.Level;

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
    private static final Logger logger = LoggerFactory.getLogger(ArchivosDetallesXML.class.getName());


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

    public Map<String, Object> generarConPlantilla(CFDI cfdi) throws IOException {

        String tipoComprobante = cfdi.getTipoDeComprobante();
        //String ruta = obtenerPlantilla(cfdi, tipoComprobante);

        try {

            String razonSocialConRegimenSocietario = empresaRepository.obtenerRazonSocialConRegimenSocietario(TenantContext.getCurrentTenant());
            String serieFolio = combinarSerieFolio(cfdi.getSerie(), cfdi.getFolio());
            String formaDePago = obtenerFormaDePago(cfdi);
            String metodoPago = obtenerMetodoPago(cfdi);
            int regimenFiscalId = Integer.parseInt(cfdi.getEmisor().getRegimen());
            String regimenFiscal = tipoRegimenRepository.obtenerRegimenFiscal(regimenFiscalId)!= null ?
                            tipoRegimenRepository.obtenerRegimenFiscal(regimenFiscalId) : "";
            long idEmpresaActual = empresaRepository.obtenerEmpresaPorUrl(TenantContext.getCurrentTenant());
            String domicilio = domicilioRepository.obtenerDomicilio(idEmpresaActual);
            String usoCFDI = obtenerUSOCFDI(cfdi);
            BigDecimal trasladado = obtenerTotalImpuestos(cfdi, false);
            BigDecimal retenido = obtenerTotalImpuestos(cfdi, true);
            BigDecimal subtotal = obtenerTotalOSubtotal(cfdi, false);
            BigDecimal total = obtenerTotalOSubtotal(cfdi, true);
            tipoComprobante = switch (tipoComprobante) {
                case "I" -> "I - Ingreso";
                case "E" -> "E - Egreso";
                default -> "P - Pago";
            };

            // Prepara el contexto de Thymeleaf
            Map<String, Object> datosRepresentacion = new HashMap<>();
            datosRepresentacion.put("razonSocialRegimenSocietario", razonSocialConRegimenSocietario);
            datosRepresentacion.put("emisor", cfdi.getEmisor().getNombre());
            datosRepresentacion.put("tipoComprobante", tipoComprobante);
            datosRepresentacion.put("rfcEmisor", cfdi.getEmisor().getRfc());
            datosRepresentacion.put("UUID", cfdi.getComplemento().getTimbreFiscalDigital().getUuid());
            datosRepresentacion.put("fechaEmision", cfdi.getFecha().toString()); // Considera formatear la fecha si es necesario
            datosRepresentacion.put("codigoPostal", cfdi.getLugarExpedicion() != null ? String.valueOf(cfdi.getLugarExpedicion()) : "");
            datosRepresentacion.put("regimenFiscal", regimenFiscal);
            datosRepresentacion.put("serieFolio", serieFolio);
            datosRepresentacion.put("formaDePago", formaDePago);
            datosRepresentacion.put("metodoDePago", metodoPago);
            datosRepresentacion.put("moneda", cfdi.getMoneda());
            datosRepresentacion.put("receptor", razonSocialConRegimenSocietario); // Nuevo: Nombre del receptor
            datosRepresentacion.put("rfcReceptor", cfdi.getReceptor().getRfc()); // Nuevo: RFC del receptor
            datosRepresentacion.put("domicilioEmpresaActual", domicilio);
            datosRepresentacion.put("UsoCFDI", usoCFDI);
            datosRepresentacion.put("subtotal",  formatoPesos.format(subtotal));
            datosRepresentacion.put("trasladado",  formatoPesos.format(trasladado));
            datosRepresentacion.put("retenido",  formatoPesos.format(retenido));
            datosRepresentacion.put("total",  formatoPesos.format(total));

            List<Map<String, String>> productos = new ArrayList<>();
            int num = 1;
            for (Concepto concepto : cfdi.getConcepto().getValores()) {
                Map<String, String> producto = new HashMap<>();
                producto.put("num", String.valueOf(num));
                producto.put("nombreProducto", concepto.getDescripcion());
                producto.put("medida", concepto.getClaveUnidad());
                producto.put("clave", concepto.getClaveProdServ());
                producto.put("cantidad", concepto.getCantidad().toString());
                producto.put("precioU",  formatoPesos.format(concepto.getValorUnitario()));
                producto.put("totalProd", formatoPesos.format(concepto.getTotal()));
                productos.add(producto);
                num++;
            }
            datosRepresentacion.put("productos", productos);

            List<CfdiRelacionados> relacionados = cfdi.getCfdiRelacionados();
            if(relacionados != null && !relacionados.isEmpty()) {
                List<Map<String, String>> cfdiRelacionadosData = new ArrayList<>();
                num = 1;
                for (CfdiRelacionados cfdiRelacionado : relacionados) {
                    Map<String, String> cfdis = new HashMap<>();
                    String uuidRelacionado = cfdiRelacionado.getRelacionado().getUuid() != null ? cfdiRelacionado.getRelacionado().getUuid() : "";
                    String tipoRelacion = cfdiRelacionado.getTipoRelacion();
                    cfdis.put("num", String.valueOf(num));
                    cfdis.put("uuidRelacionado", uuidRelacionado);
                    cfdis.put("tipoRelacion", tipoRelacion); // Podrías tener un metodo para obtener la descripción
                    cfdiRelacionadosData.add(cfdis);
                    num++;
                }
                datosRepresentacion.put("cfdiRelacionados", cfdiRelacionadosData);
            }
            return datosRepresentacion;

        } catch (Exception e) {
            // Considera usar un logger para e.printStackTrace() en un entorno de producción
            throw new IOException("Error al generar el archivo PDF: " + e.getMessage(), e);
        }
    }

    @NotNull
    private static String obtenerPlantilla(CFDI cfdi, String tipoComprobante) {
        String ruta = "";

        if(tipoComprobante.equals("E") || tipoComprobante.equals("I")) {
            int cantidadDescuentos = 0;
            List<Concepto> conceptos = cfdi.getConcepto().getValores();

            for (Concepto concepto : conceptos) {
                BigDecimal descuento = concepto.getDescuento();
                if (descuento != null && descuento.compareTo(BigDecimal.ZERO) > 0) {
                    cantidadDescuentos++;
                }
            }

            if (cantidadDescuentos == 0) {
                ruta = ruta + "representacionCFDI-Ingreso-Egreso";
            }else{
                ruta = ruta + "Plantilla-Representación CFDI - Ingreso - Egreso - con descuentos .docx";
            }
        }else{
            ruta = ruta + "Plantilla-Representación CFDI - Pagos.docx";
        }
        return ruta;
    }

    private static final DecimalFormat formatoPesos = new DecimalFormat("#,##0.00");

    private String obtenerFormaDePago(CFDI datoCFDI) {
        String formaDePago = datoCFDI.getFormaPago() != null ? datoCFDI.getFormaPago() : null;
        if (formaDePago != null) {
            formaDePago = catalogoFormaPagoRepository.obtenerFormasPago(Integer.valueOf(formaDePago));
        }else{
            formaDePago = "";
        }
        return formaDePago;
    }

    @NotNull
    private static String obtenerMetodoPago(CFDI datoCFDI) {
        String metodoPago = datoCFDI.getMetodoPago()!= null ? datoCFDI.getMetodoPago() : "";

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

    private String obtenerUSOCFDI(CFDI cfdi) {
        String usoCFDI = cfdi.getReceptor().getUsoCFDI() != null ? cfdi.getReceptor().getUsoCFDI() : null;
        if (usoCFDI != null) {
            usoCFDI = catalogoUsoCFDIRepository.obtenerUsoCFDI(usoCFDI);
        }else{
            usoCFDI = "";
        }
        return usoCFDI;
    }

    private BigDecimal obtenerTotalImpuestos(CFDI datoCFDI, boolean esRetenido) {
        BigDecimal totalImpuestos = BigDecimal.ZERO;
        for(Concepto concepto : datoCFDI.getConcepto().getValores()){
            if(esRetenido) {
                Retencion retencion = concepto.getImpuestos().getRetencion();
                if(retencion != null) {
                    totalImpuestos = totalImpuestos.add(
                            retencion.getTotal() != null ?
                                    retencion.getTotal() : BigDecimal.ZERO);
                }
            }else{
                Traslado traslado = concepto.getImpuestos().getTrasladado();
                if(traslado != null) {
                    totalImpuestos = totalImpuestos.add(
                            traslado.getTotal() != null ?
                                    traslado.getTotal() : BigDecimal.ZERO);
                }
            }
        }
        return totalImpuestos;
    }

    private BigDecimal obtenerTotalOSubtotal(CFDI datoCFDI, boolean esTotal) {
        BigDecimal total = BigDecimal.ZERO;
        for(Concepto concepto : datoCFDI.getConcepto().getValores()){
            if(esTotal) {
                total = total.add(concepto.getTotal() != null ? concepto.getTotal() : BigDecimal.ZERO);
            }else{
                total = total.add(concepto.getSubTotal() != null ? concepto.getSubTotal() : BigDecimal.ZERO);
            }
        }
        return total;
    }

    public CFDI obtenerDatosCDFDI(int idDetalleXML) throws IOException {
        XmlMapper mapeoDeXML = new XmlMapper();
        int idDatoCFDIXML = detallesXMLRepository.cosnultarIdDatoCFDI(idDetalleXML);
        String idCatalogoCFDI = datosCFDIXMLRepository.obtenerIdCatalogoCFDI(idDatoCFDIXML);
        idCatalogoCFDI = idCatalogoCFDI + ".xml";
        Integer idArchivo =archivoRepository.archivoExistente(idCatalogoCFDI);

        if(idArchivo == null){
            logger.error("No se encontró el archivo: " + idCatalogoCFDI);
            throw new FileNotFoundException("No se encontro el archivo: " + idCatalogoCFDI);
        }

        String rutaXML = archivoRepository.obtenerRutaArchivo(idArchivo);
        File file = new File(rutaXML);
        InputStream fileRead = new FileInputStream(file);
        return mapeoDeXML.readValue(fileRead, CFDI.class);
    }
}