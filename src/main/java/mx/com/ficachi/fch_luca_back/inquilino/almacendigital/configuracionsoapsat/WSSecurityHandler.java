package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;


import jakarta.xml.soap.*;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

import javax.xml.namespace.QName;
import java.security.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class WSSecurityHandler implements SOAPHandler<SOAPMessageContext> {
    private String certBase64;
    private PrivateKey privateKey;
    private String token;

    /** Asignación de los archivos para crear las solicitudes SOAP.
     * @param certBase64 Certificado con base 64.
     * @param privateKey Llave privada con formato Java Security.
     */
    public WSSecurityHandler(String certBase64, PrivateKey privateKey) {
        this.certBase64 = certBase64;
        this.privateKey = privateKey;
    }

    /** Asignación del token para autenticar la solicitud.
     * @param token Token generado por la solicitud de autenticación.
     */
    public WSSecurityHandler(String token) {
        this.token = token;
    }

    /**
     * Se encarga de darle la estructura apropiada a la solicitud SOAP.
     * @param context Solicitud a agregarle la seguridad.
     */
    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        Boolean isOutbound = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (isOutbound) {
            try {
                SOAPMessage soapMessage = context.getMessage();
                SOAPEnvelope envelope = soapMessage.getSOAPPart().getEnvelope();
                SOAPHeader header = envelope.getHeader();
                if (header == null) {
                    header = envelope.addHeader();
                }

                if(token != null){
                    context.put("Authorization", token);
                    soapMessage.getSOAPHeader().addHeaderElement(new QName("token",
                            "Authorization"));
                    soapMessage.saveChanges();
                    return true;
                }

                // Agregar namespace de WS-Security si no está presente
                if (envelope.getNamespaceURI("u") == null) {
                    envelope.addNamespaceDeclaration("u", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd");
                }

                // Crear espacio de nombres WS-Security
                SOAPElement security = header.addChildElement("Security", "o", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd");
                security.setAttributeNS("http://schemas.xmlsoap.org/soap/envelope/", "SOAP-ENV:mustUnderstand", "1");


                String timeStampXML = timeStampPart(security);

                String binSecToken = "uuid-" + UUID.randomUUID().toString() + "-1";
                SOAPElement binarySecurity = security.addChildElement("BinarySecurityToken", "o");
                binarySecurity.setAttribute("u:Id", binSecToken);
                binarySecurity.setAttribute("ValueType", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-x509-token-profile-1.0#X509v3");
                binarySecurity.setAttribute("EncodingType", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-soap-message-security-1.0#Base64Binary");
                binarySecurity.addTextNode(certBase64);

                SOAPElement signature = security.addChildElement("Signature", "", "http://www.w3.org/2000/09/xmldsig#");
                SOAPElement sigInf = signature.addChildElement("SignedInfo");
                SOAPElement canonMet = sigInf.addChildElement("CanonicalizationMethod");
                canonMet.setAttribute("Algorithm", "http://www.w3.org/2001/10/xml-exc-c14n#");
                canonMet.addTextNode("");
                SOAPElement sigMet = sigInf.addChildElement("SignatureMethod");
                sigMet.setAttribute("Algorithm", "http://www.w3.org/2000/09/xmldsig#rsa-sha1");
                sigMet.addTextNode("");
                SOAPElement ref = sigInf.addChildElement("Reference");
                ref.setAttribute("URI", "#_0");
                SOAPElement trans = ref.addChildElement("Transforms");
                SOAPElement tran = trans.addChildElement("Transform");
                tran.setAttribute("Algorithm", "http://www.w3.org/2001/10/xml-exc-c14n#");
                tran.addTextNode("");
                SOAPElement ditMet = ref.addChildElement("DigestMethod");
                ditMet.setAttribute("Algorithm", "http://www.w3.org/2000/09/xmldsig#sha1");
                ditMet.addTextNode("");
                SOAPElement digVal = ref.addChildElement("DigestValue");
                String digestBase64 = sha1Digest(timeStampXML);
                digVal.addTextNode(digestBase64);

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

                String sigre = firm(canonicalSignedInfo, privateKey);
                SOAPElement sigVal = signature.addChildElement("SignatureValue");
                sigVal.addTextNode(sigre);

                SOAPElement kyInf = signature.addChildElement("KeyInfo");
                SOAPElement secTknRef = kyInf.addChildElement("SecurityTokenReference", "o");
                SOAPElement kyInfRef = secTknRef.addChildElement("Reference", "o");
                kyInfRef.setAttribute("ValueType", "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-x509-token-profile-1.0#X509v3");
                kyInfRef.setAttribute("URI", "#" + binSecToken);

                // Guardar cambios
                soapMessage.saveChanges();
                // soapMessage.writeTo(System.out); Imprime la solicitud SOAP para revisarla.
            } catch (Exception e) {
                throw new RuntimeException("Error al agregar WS-Security al SOAP Header", e);
            }
        }
        return true;
    }

    /**
     * En este método nos encargamos de añadirle el tiempo de vida que tendrá el token para efecturar las demás
     * solicitudes, siendo que implementamos las etiquetas necesarias y regresamos solo el formato en cadena para
     * su digestión.
     * @param security Elemento (Etiqueta) a la que agregaremos el tiempo de vida.
     */
    private static String timeStampPart(SOAPElement security) throws SOAPException {
        // Crear espacio de nombres para Timestamp
        SOAPElement timestamp = security.addChildElement("Timestamp", "u");
        timestamp.setAttribute("u:Id", "_0");

        // Formato de fecha UTC
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        Calendar calendarNow = Calendar.getInstance();

        // Tiempo de creación y expiración (5 minutos de diferencia)
        String createdTime = sdf.format(calendarNow.getTime());
        calendarNow.add(Calendar.SECOND, 300); // Add 300 seconds which equals 5 minutes
        String expiresTime = sdf.format(calendarNow.getTime());

        // Agregar Created y Expires
        SOAPElement created = timestamp.addChildElement("Created", "u");
        created.addTextNode(createdTime);

        SOAPElement expires = timestamp.addChildElement("Expires", "u");
        expires.addTextNode(expiresTime);
        return "<u:Timestamp xmlns:u=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd\" u:Id=\"_0\">" +
                "<u:Created>" + createdTime + "</u:Created>" +
                "<u:Expires>" + expiresTime + "</u:Expires>" +
                "</u:Timestamp>";
    }

    /**
     * Convertimos la cadena recibida a un cifrado SHA-1 y luego lo convertimos a una cadena Base 64.
     * @param input - Cadena a modificar.
     */
    private String sha1Digest(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        digest.reset();
        digest.update(input.getBytes());
        return Base64.getEncoder().encodeToString(digest.digest());
    }

    /**
     * Se encarga de crear una firma SHA1WithRSA haciendo uso de las etiquetas dentro de SignedInfo para validar que el
     * contenido que recibe SAT es correcto y no sufrio cambios.
     * @param sourceData Cadena que contiene las etiquesta SignedInfo.
     * @param privateKey LLave Privada para autenticar la cadena.
     */
    private String firm(String sourceData, PrivateKey privateKey) throws
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException {
        Signature sig = Signature.getInstance("SHA1WithRSA");
        sig.initSign(privateKey);
        sig.update(sourceData.getBytes());

        return Base64.getEncoder().encodeToString(sig.sign());
    }

    /**
     * Manejo del fallo de autenticación.
     */
    @Override
    public boolean handleFault(SOAPMessageContext context) {
        return true;
    }

    @Override
    public void close(MessageContext context) {
    }

    /**
     *  Encargado de que el cliente WS entendiera y aceptara el header de seguridad WS-Security que el servicio del SAT espera.
     */
    @Override
    public Set<QName> getHeaders() {
        QName securityHeader = new QName("http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd",
                "Security");
        HashSet<QName> headers = new HashSet<QName>();
        headers.add(securityHeader);
        return headers;
    }
}