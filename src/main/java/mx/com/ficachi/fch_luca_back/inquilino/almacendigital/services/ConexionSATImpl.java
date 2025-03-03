package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Logger;

@Service
public class ConexionSATImpl implements ConexionSAT{

    private final static String urlAutentica = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/Autenticacion/Autenticacion.svc";
    private final static String urlAutenticaAction = "http://DescargaMasivaTerceros.gob.mx/IAutenticacion/Autentica";

    private final static String urlSolicitud = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/SolicitaDescargaService.svc";
    private final static String urlSolicitudAction = "http://DescargaMasivaTerceros.sat.gob.mx/ISolicitaDescargaService/SolicitaDescarga";

    private final static String urlVerificarSolicitud = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/VerificaSolicitudDescargaService.svc";
    private final static String urlVerificarSolicitudAction = "http://DescargaMasivaTerceros.sat.gob.mx/IVerificaSolicitudDescargaService/VerificaSolicitudDescarga";

    private final static String urlDescargarSolicitud = "https://cfdidescargamasiva.clouda.sat.gob.mx/DescargaMasivaService.svc";
    private final static String urlDescargarSolicitudAction = "http://DescargaMasivaTerceros.sat.gob.mx/IDescargaMasivaTercerosService/Descargar";

    Logger logger = Logger.getLogger(ConexionSATImpl.class.getName());

    @Override
    public String obtenerToken(InputStream certPFX, InputStream certPFXAux, char[] psw) throws UnrecoverableKeyException,
            CertificateException, KeyStoreException, IOException, NoSuchAlgorithmException, SignatureException,
            InvalidKeyException {

        PrivateKey privateKey = obtenerLlave(certPFX, psw);
        X509Certificate certificate = obtenerCertificado(certPFXAux, psw);
        String solicitudAutenticacionXML = formarXMLAutenticacion(privateKey, certificate);

        return enviarSolicitud(urlAutentica, urlAutenticaAction, null, solicitudAutenticacionXML);
    }

    @Override
    public Map<String, Object> solicitudes() {
        return Map.of();
    }

    private PrivateKey obtenerLlave(InputStream pfx, char[] psw) throws KeyStoreException, IOException,
            CertificateException, NoSuchAlgorithmException, UnrecoverableKeyException {
        KeyStore ks = KeyStore.getInstance("PKCS12");

        ks.load(pfx, psw);
        String alias = ks.aliases().nextElement();

        return (PrivateKey) ks.getKey(alias, psw);
    }

    private X509Certificate obtenerCertificado(InputStream pfx, char[] psw) throws KeyStoreException, IOException,
            CertificateException, NoSuchAlgorithmException {
        KeyStore ks = KeyStore.getInstance("PKCS12");

        ks.load(pfx, psw);
        String alias = ks.aliases().nextElement();

        return (X509Certificate) ks.getCertificate(alias);
    }

    private String formarXMLAutenticacion(PrivateKey key, X509Certificate cert) throws CertificateEncodingException,
            NoSuchAlgorithmException, SignatureException, InvalidKeyException {
        StringBuilder xml = new StringBuilder();
        StringBuilder sgnInfEtq = new StringBuilder();

        xml.append("<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:u=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd\">" +
                "<SOAP-ENV:Header>" +
                "<o:Security SOAP-ENV:mustUnderstand=\"1\" " +
                "xmlns:o=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd\">" +
                "<u:Timestamp u:Id=\"_0\">");

        String timeStmpEtq = obtenerEtiquetaTmStmp();
        String binToken = "uuid-" + UUID.randomUUID().toString() + "-1";

        xml.append(timeStmpEtq);

        String binSecTknEtq = "<o:BinarySecurityToken u:Id=\"" + binToken + "\" " +
                "ValueType=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-x509-token-profile-1.0#X509v3\" " +
                "EncodingType=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0#Base64Binary\">" +
                Base64.getEncoder().encodeToString(cert.getEncoded()) + "</o:BinarySecurityToken>";

        xml.append(binSecTknEtq);
        xml.append("<Signature xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<SignedInfo>");

        sgnInfEtq.append("<CanonicalizationMethod Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></CanonicalizationMethod>" +
                "<SignatureMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#rsa-sha1\"></SignatureMethod>" +
                "<Reference URI=\"#_0\">" +
                "<Transforms>" +
                "<Transform Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></Transform>" +
                "</Transforms>" +
                "<DigestMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#sha1\"></DigestMethod>");

        String digVal = obtenerValorDigest("<u:Timestamp xmlns:u=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd\" u:Id=\"_0\">" + timeStmpEtq);
        String digValEtq = "<DigestValue>" + digVal + "</DigestValue>";

        sgnInfEtq.append(digValEtq);
        sgnInfEtq.append("</Reference>" +
                "</SignedInfo>");

        xml.append(sgnInfEtq);

        String sgntr = firmar("<SignedInfo xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" + sgnInfEtq.toString(), key);

        String sgnEtq = "<SignatureValue>" + sgntr + "</SignatureValue>";

        xml.append(sgnEtq);
        xml.append("<KeyInfo>" +
                "<o:SecurityTokenReference>" +
                "<o:Reference ValueType=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-x509-token-profile-1.0#X509v3\" " +
                "URI=\"#" + binToken + "\"/>" +
                "</o:SecurityTokenReference>" +
                "</KeyInfo>" +
                "</Signature>" +
                "</o:Security>" +
                "</SOAP-ENV:Header>" +
                "<SOAP-ENV:Body>" +
                "<Autentica xmlns=\"http://DescargaMasivaTerceros.gob.mx\"/>" +
                "</SOAP-ENV:Body>" +
                "</SOAP-ENV:Envelope>");

        return xml.toString();
    }

    private String obtenerEtiquetaTmStmp(){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar now = Calendar.getInstance();
        String created = simpleDateFormat.format(now.getTime());
        now.add(Calendar.SECOND, 300);
        String expires = simpleDateFormat.format(now.getTime());

        return  "<u:Created>" + created + "</u:Created>" +
                "<u:Expires>" + expires + "</u:Expires>" +
                "</u:Timestamp>";
    }

    private String obtenerValorDigest(String tmStmpEtq) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        digest.reset();
        digest.update(tmStmpEtq.getBytes());

        return Base64.getEncoder().encodeToString(digest.digest());
    }

    private String firmar(String signedInfoEtq, PrivateKey key) throws NoSuchAlgorithmException, InvalidKeyException,
            SignatureException {
        Signature firma = Signature.getInstance("SHA1WithRSA");
        firma.initSign(key);
        firma.update(signedInfoEtq.getBytes());

        return Base64.getEncoder().encodeToString(firma.sign());
    }

    private String enviarSolicitud(String urlSolicitud, String accion, String authorization, String xml) throws IOException {
        URL url = new URL(urlSolicitud);

        HttpURLConnection conection = (HttpURLConnection) url.openConnection();

        // Set timeout as per needs
        conection.setConnectTimeout(20000);
        conection.setReadTimeout(20000);

        // Set DoOutput to true if you want to use URLConnection for output.
        // Default is false
        conection.setDoOutput(true);

        // Set Headers
        conection.setRequestProperty("Accept-Charset", "UTF_8");
        conection.setRequestProperty("Content-type", "text/xml; charset=utf-8");
        conection.setRequestProperty("SOAPAction", accion);

        if (authorization != null)
            conection.setRequestProperty("Authorization", authorization);

        // Write XML
        OutputStream outputStream = conection.getOutputStream();
        outputStream.write(xml.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
        outputStream.close();

        InputStream inputStream = conection.getInputStream();

        // Read XML
        byte[] res = new byte[2048];
        int i;
        StringBuilder response = new StringBuilder();
        while ((i = inputStream.read(res)) != -1) {
            response.append(new String(res, 0, i));
        }
        inputStream.close();

        Document doc = traducirRespuesta(response.toString());

        //Verify XML document is build correctly
        if (doc != null)
            return doc.getElementsByTagName("AutenticaResult").item(0).getTextContent();

        return null;
    }

    private static Document traducirRespuesta(String xmlString) {
        //Parser that produces DOM object trees from XML content
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        //API to obtain DOM Document instance
        DocumentBuilder builder;
        try {
            //Create DocumentBuilder with default configuration
            builder = factory.newDocumentBuilder();

            //Parse the content to Document object
            return builder.parse(new InputSource(new StringReader(xmlString)));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

}