package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Descarga {
    private Logger logger = Logger.getLogger(Descarga.class.getName());

    /**
     * Se encarga del formato de la solicitud SOAP para descargar un paquete de CFDIs.
     * @param certificate Certificado del interesado.
     * @param privateKey Llave privada del interesado.
     * @param rfcSolicitante RFC del interesado.
     * @param idPackage Identificador del paquete a descargar (Se obtiene por medio de la verificación).
     * @param token Cadena para autenticarnos ante el SAT (Se obtiene por medio de la Autenticación).
     */
    public Map<String, Object> generarSolicitudDescarga(X509Certificate certificate, PrivateKey privateKey, String rfcSolicitante,
                                                        String idPackage, String token)
            throws NoSuchAlgorithmException, InvalidKeyException, SignatureException, CertificateEncodingException, IOException, ParserConfigurationException {

        String canonicalTimestamp = "<des:PeticionDescargaMasivaTercerosEntrada xmlns:des=\"http://DescargaMasivaTerceros.sat.gob.mx\">" +
                "<des:peticionDescarga IdPaquete=\"" + idPackage + "\" RfcSolicitante=\"" + rfcSolicitante + "></des:peticionDescarga>" +
                "</des:PeticionDescargaMasivaTercerosEntrada>";

        String digestBase64 = Base64.getEncoder().encodeToString(FormatearEFirma.sha1Digest(canonicalTimestamp));

        String canonicalSignedInfo = "<SignedInfo xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<CanonicalizationMethod Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></CanonicalizationMethod>" +
                "<SignatureMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#rsa-sha1\"></SignatureMethod>" +
                "<Reference URI=\"#_0\">" +
                "<Transforms>" +
                "<Transform Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></Transform>" +
                "</Transforms>" +
                "<DigestMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#sha1\"></DigestMethod>" +
                "<DigestValue>" + digestBase64 + "</DigestValue>" +
                "</Reference>" +
                "</SignedInfo>";

        String sigre = Base64.getEncoder().encodeToString(FormatearEFirma.firm(canonicalSignedInfo, privateKey));

        String solicitud = ("<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:u=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd\" xmlns:des=\"http://DescargaMasivaTerceros.sat.gob.mx\" xmlns:xd=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<s:Header/>" +
                "<s:Body>" +
                "<des:PeticionDescargaMasivaTercerosEntrada>" +
                "<des:peticionDescarga IdPaquete=\"" + idPackage + "\" RfcSolicitante=\"" + rfcSolicitante + "\">" +
                "<Signature xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<SignedInfo>" +
                "<CanonicalizationMethod Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"/>" +
                "<SignatureMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#rsa-sha1\"/>" +
                "<Reference URI=\"#_0\">" +
                "<Transforms>" +
                "<Transform Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"/>" +
                "</Transforms>" +
                "<DigestMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#sha1\"/>" +
                "<DigestValue>" + digestBase64 + "</DigestValue>" +
                "</Reference>" +
                "</SignedInfo>" +
                "<SignatureValue>" + sigre + "</SignatureValue>" +
                "<KeyInfo>" +
                "<X509Data>" +
                "<X509IssuerSerial>" +
                "<X509IssuerName>" + certificate.getIssuerX500Principal() + "</X509IssuerName>" +
                "<X509SerialNumber>" + certificate.getSerialNumber() + "</X509SerialNumber>" +
                "</X509IssuerSerial>" +
                "<X509Certificate>" + Base64.getEncoder().encodeToString(certificate.getEncoded()) + "</X509Certificate>" +
                "</X509Data>" +
                "</KeyInfo>" +
                "</Signature>" +
                "</des:peticionDescarga>" +
                "</des:PeticionDescargaMasivaTercerosEntrada>" +
                "</s:Body>" +
                "</s:Envelope>");
        logger.log(Level.INFO, "Solicitud: {}", solicitud);
        return usarCliente(solicitud, token, idPackage + ".zip");
    }

    /**
     * Debido a que la pagina wsdl para descargar los stubs de la descarga masiva no se encuentra funcional a día de hoy,
     *  me vi en la necesidad de crear mi propio cliente que consumiera este servicio.
     * @param xml Estructura de la solicitud completa.
     * @param authorization Token de autenticación.
     * @param nombre Nombre del archivo zip que contiene los CFDIs.
     */
    private Map<String, Object> usarCliente(String xml, String authorization, String nombre) throws IOException, ParserConfigurationException {
        URL url = new URL("https://cfdidescargamasiva.clouda.sat.gob.mx/DescargaMasivaService.svc");

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        // Set timeout as per needs
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);

        // Set DoOutput to true if you want to use URLConnection for output.
        // Default is false
        conn.setDoOutput(true);

        // Set Headers
        conn.setRequestProperty("Accept-Charset", "UTF_8");
        conn.setRequestProperty("Content-type", "text/xml; charset=utf-8");
        conn.setRequestProperty("SOAPAction", "http://DescargaMasivaTerceros.sat.gob.mx/IDescargaMasivaTercerosService/Descargar");
        conn.setRequestProperty("Authorization", authorization);

        // Write XML
        OutputStream outputStream = conn.getOutputStream();
        outputStream.write(xml.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
        outputStream.close();

        InputStream inputStream = conn.getInputStream();

        // Read XML
        byte[] res = new byte[2048];
        int i;
        StringBuilder response = new StringBuilder();
        while ((i = inputStream.read(res)) != -1) {
            response.append(new String(res, 0, i));
        }
        inputStream.close();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // 🔒 Seguridad contra XXE
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        DocumentBuilder builder;
        Document doc = null;

        try {
            logger.log(Level.INFO, "Respuesta: {}", response);
            builder = factory.newDocumentBuilder();
            doc = builder.parse(new InputSource(new StringReader(response.toString())));
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (doc != null) {
            String paqueteBase64 = doc.getElementsByTagName("Paquete")
                    .item(0)
                    .getTextContent();
            String mensaje = doc.getElementsByTagName("h:respuesta")
                    .item(0)
                    .getAttributes()
                    .getNamedItem("Mensaje").getTextContent();
            String codigo = doc.getElementsByTagName("h:respuesta")
                    .item(0)
                    .getAttributes()
                    .getNamedItem("CodEstatus").getTextContent();
            byte[] bytesPaquete = Base64.getDecoder().decode(paqueteBase64);

            InputStream archivoComprimido = new ByteArrayInputStream(bytesPaquete);
            String rutaCompleta = FilesPath.pathGenerator(
                    TenantContext.getCurrentRfc(), nombre);
            FilesPath.saveFile(archivoComprimido, rutaCompleta, true);
            return Map.of(
                    "Estatus", paqueteBase64 == null ? "5" : "0",
                    "CodigoEstado", codigo,
                    "Mensaje", mensaje
            );
            }
        return Map.of("Estatus: ", 5);
    }

}