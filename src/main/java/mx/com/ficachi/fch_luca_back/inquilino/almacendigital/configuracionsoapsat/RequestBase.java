package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

abstract class RequestBase {

    private String xml;
    private final String url;
    private final String soapAction;

    /**
     * Constructor of RequestBase class
     *
     * @param url
     * @param soapAction
     */
    protected RequestBase(String url, String soapAction) {
        this.xml = null;
        this.url = url;
        this.soapAction = soapAction;
    }

    protected void setXml(String xml) {
        this.xml = xml;
    }

    /**
     * Get result of a previously obtained XML
     *
     * @param xmlResponse
     * @return
     */
    protected abstract String getResult(String xmlResponse) throws ParserConfigurationException, IOException, SAXException;

    /**
     * Create digest SHA1 from a String and returning a Base64 String
     *
     * @param sourceData
     * @return
     * @throws NoSuchAlgorithmException
     */
    protected String createDigest(String sourceData) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        digest.reset();
        digest.update(sourceData.getBytes());

        return Base64.getEncoder().encodeToString(digest.digest());
    }

    /**
     * Sign SHA1 with private key and a String and returning a Base64 String
     *
     * @param sourceData
     * @param privateKey
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws SignatureException
     */
    protected String sign(String sourceData, PrivateKey privateKey) throws
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException {
        Signature sig = Signature.getInstance("SHA1WithRSA");
        sig.initSign(privateKey);
        sig.update(sourceData.getBytes());

        return Base64.getEncoder().encodeToString(sig.sign());
    }

    /**
     * Create HttpURLConnection to send previously created XML
     *
     * @return
     * @throws IOException
     */
    protected String send(String authorization) throws IOException, ParserConfigurationException, SAXException {
        HttpURLConnection conn = getHttpURLConnection(authorization);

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

        return getResult(response.toString());
    }

    private @NotNull HttpURLConnection getHttpURLConnection(String authorization) throws IOException {
        URL newUrl = new URL(this.url);

        HttpURLConnection conn = (HttpURLConnection) newUrl.openConnection();

        // Set timeout as per needs
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);

        // Set DoOutput to true if you want to use URLConnection for output.
        // Default is false
        conn.setDoOutput(true);

        // Set Headers
        conn.setRequestProperty("Accept-Charset", "UTF_8");
        conn.setRequestProperty("Content-type", "text/xml; charset=utf-8");
        conn.setRequestProperty("SOAPAction", soapAction);

        if (authorization != null)
            conn.setRequestProperty("Authorization", authorization);
        return conn;
    }

    /**
     * Convert a String to XMl (Document Object)
     *
     * @param xmlString
     * @return
     */
    protected static Document convertStringToXMLDocument(String xmlString)
            throws ParserConfigurationException, IOException, SAXException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // 🔒 Protección contra XXE
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        DocumentBuilder builder = factory.newDocumentBuilder();

        return builder.parse(new InputSource(new StringReader(xmlString)));
    }
}