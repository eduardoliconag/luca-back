package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.generacionarchivos;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.Utilities;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class HeaderFooterPDF extends PdfPageEventHelper {

    private static final Logger logger = Logger.getLogger(HeaderFooterPDF.class.getName());

    private Image logo;
    // Setters para inyectar los datos necesarios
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

    protected BaseFont openSans7N;
    protected Font openSans7NFont;
    protected Font openSans9NFont;
    protected Font openSans10NFont;
    protected Font openSans14NFont;
    protected Font openSans8_5CursiveFont;

    private PdfTemplate pdfTemplate;

    public HeaderFooterPDF() {
        try {
            // Cargar BaseFont (estos son temporales para crear los objetos Font)
            URL openSansRegularUrl = new ClassPathResource("fonts/OpenSans-Regular.ttf").getURL();
            URL openSansBoldUrl = new ClassPathResource("fonts/OpenSans-Bold.ttf").getURL();
            URL arialUrl = new ClassPathResource("fonts/arial.ttf").getURL();
            URL arialBoldUrl = new ClassPathResource("fonts/arialbd.ttf").getURL();

            BaseFont opnSsNormal = BaseFont.createFont(openSansRegularUrl.toExternalForm(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont opnSsNegrita = BaseFont.createFont(openSansBoldUrl.toExternalForm(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont arialNormal = BaseFont.createFont(arialUrl.toExternalForm(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont arialBold = BaseFont.createFont(arialBoldUrl.toExternalForm(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            openSans7NFont = new Font(opnSsNormal, 8.5f, Font.NORMAL);
            openSans9NFont = new Font(opnSsNormal, 9f, Font.NORMAL);
            openSans10NFont = new Font(arialNormal, 8.5f, Font.NORMAL);
            openSans14NFont = new Font(arialBold, 14f, Font.NORMAL);
            openSans8_5CursiveFont = new Font(opnSsNormal, 8.5f, Font.ITALIC, new BaseColor(64, 64, 64));

            // Cargar logo
            URL logoUrl = new ClassPathResource("images/FicachiLogo.png").getURL();
            logo = Image.getInstance(logoUrl);
            logo.scaleAbsolute(Utilities.convertCmToPoints(2.6f), Utilities.convertCmToPoints(1.62f));

        } catch (DocumentException | IOException e) {
            logger.log(Level.SEVERE, "Error al cargar recursos para HeaderFooterPDF", e);
        }
    }

    @Override
    public void onOpenDocument(PdfWriter writer, Document document) {
        pdfTemplate = writer.getDirectContent().createTemplate(40, 20);
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        // Encabezado
        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);
        headerTable.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());

        // Columna 1: Logo
        PdfPCell logoCell = new PdfPCell(logo);
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPaddingLeft(0);
        headerTable.addCell(logoCell);

        // Columna : Nombre Completo / Razón Social + Régimen de la Empresa
        PdfPCell companyInfoCell = new PdfPCell();
        companyInfoCell.setBorder(Rectangle.NO_BORDER);
        companyInfoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        companyInfoCell.setVerticalAlignment(Element.ALIGN_CENTER);
        // ***** CAMBIO: Usar openSans14NFont directamente *****
        Paragraph companyName = new Paragraph(this.nombreEmpresa, openSans14NFont);
        companyName.setAlignment(Element.ALIGN_CENTER);
        companyInfoCell.addElement(companyName);
        companyInfoCell.setPaddingBottom(Utilities.convertCmToPoints(0.1f));
        headerTable.addCell(companyInfoCell);

        // Columna 3: Título "REPRESENTACIÓN DE CFDI"
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        titleCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        titleCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        Paragraph titlePara = new Paragraph("REPRESENTACIÓN DE CFDI", openSans10NFont);
        titlePara.setAlignment(Element.ALIGN_RIGHT);
        titleCell.addElement(titlePara);
        titleCell.setPaddingTop(Utilities.convertCmToPoints(0.8f));
        headerTable.addCell(titleCell);

        headerTable.writeSelectedRows(0, -1, document.leftMargin(), document.getPageSize().getHeight() - Utilities.convertCmToPoints(0.3f), writer.getDirectContent());

        // Línea divisoria del encabezado
        writer.getDirectContent().setLineWidth(Utilities.convertPointsToFloat(3));
        writer.getDirectContent().setColorStroke(new BaseColor(71, 125, 175));
        writer.getDirectContent().moveTo(document.leftMargin(), document.getPageSize().getHeight() - Utilities.convertCmToPoints(2.4f) + 5);
        writer.getDirectContent().lineTo(document.getPageSize().getWidth() - document.rightMargin(), document.getPageSize().getHeight() - Utilities.convertCmToPoints(2.4f) + 5);
        writer.getDirectContent().stroke();

        // Pie de página
        PdfPTable footerTable = new PdfPTable(2);
        footerTable.setWidthPercentage(100);
        footerTable.setTotalWidth(document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin());

        try {
            footerTable.setWidths(new float[]{0.7f, 0.3f});
        } catch (DocumentException e) {
            logger.log(Level.SEVERE, "Error al establecer las anchuras de la tabla del pie de página", e);
        }

        // Línea divisoria del pie de página
        writer.getDirectContent().setLineWidth(Utilities.convertPointsToFloat(3));
        writer.getDirectContent().setColorStroke(new BaseColor(71, 125, 175));
        writer.getDirectContent().moveTo(document.leftMargin(), document.bottomMargin() + 5);
        writer.getDirectContent().lineTo(document.getPageSize().getWidth() - document.rightMargin(), document.bottomMargin() + 5);
        writer.getDirectContent().stroke();

        // Domicilio Fiscal
        PdfPCell domicilioCell = new PdfPCell(new Phrase("Domicilio Fiscal: " + this.domicilioFiscal, openSans8_5CursiveFont));
        domicilioCell.setBorder(Rectangle.NO_BORDER);
        domicilioCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        footerTable.addCell(domicilioCell);

        // Número de página
        Phrase pagePhrase = new Phrase();
        pagePhrase.add(new Chunk(writer.getPageNumber() + " de ", openSans7NFont));

        try {
            Image totalPagesImage = Image.getInstance(pdfTemplate);
            // Puedes ajustar los offsets X e Y si el número 'N' no se alinea perfectamente
            // X: mover horizontalmente (positivo a la derecha)
            // Y: mover verticalmente (positivo hacia arriba)
            pagePhrase.add(new Chunk(totalPagesImage, 0f, 0f)); // 0f, 0f es el punto de inicio
        } catch (BadElementException e) {
            logger.severe("Error al generar la paginacion del PDF: " + e.getMessage());
        }

        PdfPCell pageNumCell = new PdfPCell(pagePhrase);
        pageNumCell.setBorder(Rectangle.NO_BORDER);
        pageNumCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        pageNumCell.setPaddingRight(20f);
        footerTable.addCell(pageNumCell);

        footerTable.writeSelectedRows(0, -1, document.leftMargin(), document.bottomMargin(), writer.getDirectContent());

    }

    @Override
    public void onCloseDocument(PdfWriter writer, Document document) {
        // El pdfTemplate ya tiene su tamaño asignado en onOpenDocument
        ColumnText.showTextAligned(pdfTemplate, Element.ALIGN_CENTER, new Phrase(String.valueOf(writer.getPageNumber()), new Font(openSans7N, 21f)),
                2.7f, 0f, 0);
    }
}