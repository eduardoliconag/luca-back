package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

public class Main {

    private Main() {}

    static final String URL_AUTENTICA = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/Autenticacion/Autenticacion.svc";
    static final String URL_AUTENTICAACTION = "http://DescargaMasivaTerceros.gob.mx/IAutenticacion/Autentica";

    static final String URL_SOLICITUD = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/SolicitaDescargaService.svc";
    static final String URL_SOLICITUD_ACTION = "http://DescargaMasivaTerceros.sat.gob.mx/ISolicitaDescargaService/SolicitaDescarga";

    static final String URL_VERIFICAR_SOLICITUD = "https://cfdidescargamasivasolicitud.clouda.sat.gob.mx/VerificaSolicitudDescargaService.svc";
    static final String URL_VERIFICAR_SOLICITUD_ACTION = "http://DescargaMasivaTerceros.sat.gob.mx/IVerificaSolicitudDescargaService/VerificaSolicitudDescarga";

    static final String URL_DESCARGAR_SOLICITUD = "https://cfdidescargamasiva.clouda.sat.gob.mx/DescargaMasivaService.svc";
    static final String URL_DESCARGAR_SOLICITUD_ACTION = "http://DescargaMasivaTerceros.sat.gob.mx/IDescargaMasivaTercerosService/Descargar";

    static final char[] pwdPFX = "12345678a".toCharArray(); // PFX's password
    static final String RFC = "LOVJ000827HG3";
    static final String DATESTART = "2024-02-24"; // yyyy-MM-dd
    static final String DATEEND = "2025-02-24"; // yyyy-MM-dd

    static X509Certificate certificate = null;
    static PrivateKey privateKey = null;

    /**
     * Get a certificate through a pfx file
     *
     * @param file
     * @return
     * @throws KeyStoreException
     * @throws IOException
     * @throws CertificateException
     * @throws NoSuchAlgorithmException
     */
    public static X509Certificate getCertificate(InputStream file)
            throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(file, pwdPFX);
        String alias = ks.aliases().nextElement();

        return (X509Certificate) ks.getCertificate(alias);
    }

    /**
     * Get a private key through a pfx file
     *
     * @param file
     * @return
     * @throws KeyStoreException
     * @throws IOException
     * @throws CertificateException
     * @throws NoSuchAlgorithmException
     * @throws UnrecoverableKeyException
     */
    public static PrivateKey getPrivateKey(InputStream file)
            throws KeyStoreException,
            IOException,
            CertificateException,
            NoSuchAlgorithmException,
            UnrecoverableKeyException {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(file, pwdPFX);
        String alias = ks.aliases().nextElement();

        return (PrivateKey) ks.getKey(alias, pwdPFX);
    }

    /**
     * Get XML response through SAT's web service and extract token from it
     *
     * @return
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws SignatureException
     * @throws InvalidKeyException
     * @throws CertificateEncodingException
     */
    public static String getToken()
            throws IOException,
            NoSuchAlgorithmException,
            SignatureException,
            InvalidKeyException,
            CertificateEncodingException, ParserConfigurationException, SAXException {
        Authentication authentication = new Authentication(URL_AUTENTICA, URL_AUTENTICAACTION);
        authentication.generate(certificate, privateKey);

        return authentication.send(null);
    }

    /**
     * Get XML response through SAT's web service and extract idRequest from it
     *
     * @param token
     * @return
     * @throws CertificateEncodingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws SignatureException
     * @throws IOException
     */
    public static String getRequest(String token)
            throws CertificateEncodingException,
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException,
            IOException, ParserConfigurationException, SAXException {
        Request request = new Request(URL_SOLICITUD, URL_SOLICITUD_ACTION);
        request.setTypeRequest("CFDI");

        // Send empty in rfcEmisor if you want to get receiver packages
        // or send empty in rfcReceptor if you want to get sender packages
        request.generate(certificate, privateKey, RFC, "", RFC, DATESTART, DATEEND);

        return request.send(token);
    }

    /**
     * Get XML response through SAT's web service and extract idPackages from it
     *
     * @param token
     * @param idRequest
     * @return
     * @throws CertificateEncodingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws SignatureException
     * @throws IOException
     */
    public static String getVerifyRequest(String token, String idRequest)
            throws CertificateEncodingException,
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException,
            IOException, ParserConfigurationException, SAXException {
        VerifyRequest verifyRequest = new VerifyRequest(URL_VERIFICAR_SOLICITUD, URL_VERIFICAR_SOLICITUD_ACTION);
        verifyRequest.generate(certificate, privateKey, idRequest, RFC);

        return verifyRequest.send(token);
    }

    /**
     * Get XML response through SAT's web service and extract Base64's package from it
     *
     * @param token
     * @param idPackage
     * @return
     * @throws IOException
     * @throws CertificateEncodingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws SignatureException
     */
    public static String getDownload(String token, String idPackage)
            throws IOException,
            CertificateEncodingException,
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException, ParserConfigurationException, SAXException {
        Download download = new Download(URL_DESCARGAR_SOLICITUD, URL_DESCARGAR_SOLICITUD_ACTION);
        download.generate(certificate, privateKey, RFC, idPackage);

        return download.send(token);
    }

    /**
     * Decodes a URL encoded string using `UTF-8`
     *
     * @param value
     * @return
     */
    public static String decodeValue(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex) {
            throw new RuntimeException(ex.getCause());
        }
    }

    public static void setCertificate(X509Certificate certificate) {
        Main.certificate = certificate;
    }

    public static void setPrivateKey(PrivateKey privateKey) {
        Main.privateKey = privateKey;
    }
}