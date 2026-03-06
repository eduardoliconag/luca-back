package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.generacionarchivos;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

@Slf4j
@Component
public class HeaderFooterPDF extends PdfPageEventHelper {

    private static final Logger logger = Logger.getLogger(HeaderFooterPDF.class.getName());

    private Image logo;
    // Setters para inyectar los datos necesarios para el encabezado y pie de la representación CFDI
    @Setter
    private String title;
    @Setter
    private String folio;
    @Setter
    private String solicitante;
    @Setter
    private String fecha;
    @Setter
    private String solOAuto;
    @Setter
    private String tipoFecha;
    @Setter
    private String nombreEmpresa;
    @Setter
    private String domicilioFiscal;
    @Setter
    private String rfc;
    //datos Incidencias
    @Setter
    private String fechaDescarga;
    @Setter
    private String ejercicio;
    @Setter
    private String periodo;
    @Setter
    private boolean esReporte;

    // Setters para inyectar los datos necesarios para el encabezado y pie de las incidencias
    protected BaseFont openSansNormal;
    protected BaseFont openSansNegrita;
    protected BaseFont arialNormal;
    protected BaseFont arialBold;
    protected Font openSans8_5NFont;
    protected Font openSans9NFont;
    protected Font openSans9BoldFont;
    protected Font arial8_5Font;
    protected Font arial14NFont;
    protected Font openSans8_5CursiveFont;

    private PdfTemplate pdfTemplate;

    public HeaderFooterPDF() throws DocumentException, IOException {
        BaseFont fallback = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);

        try {
            InputStream openSansStream = new ClassPathResource("fonts/OpenSans-Regular.ttf").getInputStream();
            InputStream openSansBold = new ClassPathResource("fonts/OpenSans-Bold.ttf").getInputStream();
            InputStream arialStream = new ClassPathResource("fonts/arial.ttf").getInputStream();
            InputStream arialBoldStream = new ClassPathResource("fonts/arialbd.ttf").getInputStream();

            byte[] openSansBytes = openSansStream.readAllBytes();
            byte[] boldBytes = openSansBold.readAllBytes();
            byte[] arialBytes = arialStream.readAllBytes();
            byte[] arialBoldBytes = arialBoldStream.readAllBytes();

            // ✅ Asignación a campos de clase
            openSansNormal = BaseFont.createFont("OpenSans-Regular.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, openSansBytes, null);
            openSansNegrita = BaseFont.createFont("OpenSans-Bold.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, boldBytes, null);
            arialNormal = BaseFont.createFont("Arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, arialBytes, null);
            arialBold = BaseFont.createFont("Arial-Bold.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, arialBoldBytes, null);

            // ✅ Fonts utilizando los campos correctamente
            openSans8_5NFont = new Font(openSansNormal != null ? openSansNormal : fallback, 8.5f, Font.NORMAL);
            openSans8_5NFont = new Font(openSansNormal != null ? openSansNormal : fallback, 8.5f, Font.NORMAL);
            openSans9NFont = new Font(openSansNormal != null ? openSansNormal : fallback, 9f, Font.NORMAL);
            openSans9BoldFont = new Font(openSansNormal != null ? openSansNormal : fallback, 9f, Font.BOLD);
            arial8_5Font = new Font(arialNormal != null ? arialNormal : fallback, 8.5f, Font.NORMAL);
            arial14NFont = new Font(arialBold != null ? arialBold : fallback, 14f, Font.NORMAL);
            openSans8_5CursiveFont = new Font(openSansNormal != null ? openSansNormal : fallback, 8.5f, Font.ITALIC, new BaseColor(64, 64, 64));

            // ✅ Logo
            URL logoUrl = new ClassPathResource("images/logo_fch_soluciones_WBG.png").getURL();
            logo = Image.getInstance(logoUrl);
            logo.scaleAbsolute(Utilities.convertCmToPoints(3.5f), Utilities.convertCmToPoints(1.5f));

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al cargar fuentes o logo. Usando fuentes por defecto.", e);

            openSans8_5NFont = new Font(fallback, 8.5f, Font.NORMAL);
            openSans9NFont = new Font(fallback, 9f, Font.NORMAL);
            arial8_5Font = new Font(fallback, 8.5f, Font.NORMAL);
            arial14NFont = new Font(fallback, 14f, Font.NORMAL);
            openSans8_5CursiveFont = new Font(fallback, 8.5f, Font.ITALIC);
        }
    }


    @Override
    public void onOpenDocument(PdfWriter writer, Document document) {
        pdfTemplate = writer.getDirectContent().createTemplate(40, 20);
    }

    /**
     *Metodo el cual se encarga de generar el encabezado con el logo y datos de la empresa,
     * el pie de página con la dirección de la empresa y la paginación
     * @param writer la instancia de PdfWriter que se utiliza para escribir el PDF
     * @param document el documento PDF que se está generando
     */
    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        // Encabezado
        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);

        try {
            headerTable.setWidths(new float[]{2.5f, 3.5f, 3f});
        } catch (DocumentException e) {
            throw new IllegalArgumentException("Error al establecer el ancho de las columnas del encabezado. " + e.getMessage());
        }

        headerTable.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());

        // Columna 1: Logo
        PdfPCell logoCell = new PdfPCell(logo);
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        logoCell.setVerticalAlignment(Element.ALIGN_TOP);
        logoCell.setPaddingLeft(0);
        headerTable.addCell(logoCell);

        // Columna: Nombre Completo / Razón Social + Régimen de la Empresa
        PdfPCell companyInfoCell = new PdfPCell();
        companyInfoCell.setBorder(Rectangle.NO_BORDER);
        companyInfoCell.setVerticalAlignment(Element.ALIGN_CENTER);
        Paragraph companyName;
        if (esReporte) {
            companyName = new Paragraph("DETALLES XML" + " \n " + this.nombreEmpresa, openSans9BoldFont);
            companyInfoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        } else {
            companyName = new Paragraph(this.nombreEmpresa, arial14NFont);
            companyInfoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        }

        companyName.setAlignment(Element.ALIGN_CENTER);
        companyInfoCell.addElement(companyName);
        companyInfoCell.setPaddingBottom(Utilities.convertCmToPoints(0.1f));
        headerTable.addCell(companyInfoCell);

        // Columna 3: Título "REPRESENTACIÓN DE CFDI"
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph titlePara;
        if (esReporte) {
            titlePara = new Paragraph("Fecha de Descarga: " + this.fechaDescarga + " \n " +
                    "Ejercicio-Periodo: " + this.periodo + "-" + this.ejercicio, openSans9BoldFont);
        } else {
            titlePara = new Paragraph("REPRESENTACIÓN DE CFDI", arial8_5Font);
        }
        titlePara.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(titlePara);
        titleCell.setPaddingTop(Utilities.convertCmToPoints(0.8f));
        headerTable.addCell(titleCell);
        headerTable.writeSelectedRows(0, -1, document.leftMargin(),
                document.getPageSize().getHeight() - Utilities.convertCmToPoints(0.3f), writer.getDirectContent());

        // Línea divisoria del encabezado
        writer.getDirectContent().setLineWidth(Utilities.convertPointsToFloat(3));
        writer.getDirectContent().setColorStroke(new BaseColor(71, 125, 175));
        writer.getDirectContent().moveTo(document.leftMargin(),
                document.getPageSize().getHeight() - Utilities.convertCmToPoints(2.4f) + 5);
        writer.getDirectContent().lineTo(document.getPageSize().getWidth() - document.rightMargin(),
                document.getPageSize().getHeight() - Utilities.convertCmToPoints(2.4f) + 5);
        writer.getDirectContent().stroke();

        // Pie de página
        PdfPTable footerTable = new PdfPTable(2);
        footerTable.setWidthPercentage(100);
        footerTable.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin()
                - document.rightMargin());

        try {
            footerTable.setWidths(new float[]{0.7f, 0.3f});
        } catch (DocumentException e) {
            logger.log(Level.SEVERE, "Error al establecer las anchuras de la tabla del pie de página", e);
        }

        // Línea divisoria del pie de página
        writer.getDirectContent().setLineWidth(Utilities.convertPointsToFloat(3));
        writer.getDirectContent().setColorStroke(new BaseColor(71, 125, 175));
        writer.getDirectContent().moveTo(document.leftMargin(), document.bottomMargin() + 5);
        writer.getDirectContent().lineTo(document.getPageSize().getWidth() - document.rightMargin(),
                document.bottomMargin() + 5);
        writer.getDirectContent().stroke();

        // Domicilio Fiscal
        PdfPCell domicilioCell = new PdfPCell(new Phrase("Domicilio Fiscal: " + this.domicilioFiscal,
                openSans8_5CursiveFont));
        domicilioCell.setBorder(Rectangle.NO_BORDER);
        domicilioCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        footerTable.addCell(domicilioCell);

        // Número de página
        Phrase pagePhrase = new Phrase();
        pagePhrase.add(new Chunk(writer.getPageNumber() + " de ", openSans8_5NFont));

        try {
            Image totalPagesImage = Image.getInstance(pdfTemplate);
            pagePhrase.add(new Chunk(totalPagesImage, 0f, 0f)); // 0f, 0f es el punto de inicio
        } catch (BadElementException e) {
            logger.severe("Error al generar la paginacion del PDF: " + e.getMessage());
        }

        PdfPCell pageNumCell = new PdfPCell(pagePhrase);
        pageNumCell.setBorder(Rectangle.NO_BORDER);
        pageNumCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        pageNumCell.setPaddingRight(20f);
        footerTable.addCell(pageNumCell);
        footerTable.writeSelectedRows(0, -1, document.leftMargin(), document.bottomMargin(),
                writer.getDirectContent());
    }

    @Override
    public void onCloseDocument(PdfWriter writer, Document document) {
        // El pdfTemplate ya tiene su tamaño asignado en onOpenDocument
        ColumnText.showTextAligned(pdfTemplate, Element.ALIGN_CENTER,
                                        new Phrase(String.valueOf(writer.getPageNumber()),
                                            new Font(openSansNormal, 21f)), 2.7f, 0f, 0);
    }
}