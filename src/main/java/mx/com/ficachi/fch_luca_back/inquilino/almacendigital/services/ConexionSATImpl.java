package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.sat.ws.auth.Autenticacion;
import com.sat.ws.auth.IAutenticacion;
import com.sat.ws.request.*;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import jakarta.xml.ws.handler.MessageContext;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.FormatearEFirma;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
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


    /**
     * Obtenemos el token del SAT por medio de nuestras credenciales
     * @param certificado Certificado ya desencriptado,
     * @param llave Llave desencriptada.
     * @return
     */
    @Override
    public String obtenerToken(String certificado, PrivateKey llave) {
        Autenticacion service = new Autenticacion();
        IAutenticacion port = service.getBasicHttpBindingIAutenticacion();
        BindingProvider bindingProvider = (BindingProvider) port;
        List<Handler> handlerChain = new ArrayList<>();
        handlerChain.add(new WSSecurityHandler(certificado, llave));
        bindingProvider.getBinding().setHandlerChain(handlerChain);

        // Llamar al WS del SAT
        return "WRAP access_token=\"" + port.autentica() + "\"";
    }

    /**
     * Obtenemos el identificador de la solicitud que se realiza para luego proceder a su consulta y/o descarga.
     * @param certificado Certificado del solicitante.
     * @param llave Llave Privada del solicitante.
     * @param inicio Fecha desde la que se consultaran los CFDIs.
     * @param fin Fecha hasta la que se consultaran los CFDIs.
     * @param token Token generado.
     * @param rfc RFC del solicitante.
     * @return Identificador de la solicitud.
     */
    @Override
    public Map<String, Object> hacerSolicitud(X509Certificate certificado, PrivateKey llave, LocalDate inicio,
                                              LocalDate fin, String token, String rfc)
            throws Exception {
        // Crear la instancia del servicio y el puerto
        SolicitaDescargaService service = new SolicitaDescargaService();
        ISolicitaDescargaService port = service.getBasicHttpBindingISolicitaDescargaService();

        BindingProvider bindingProvider = (BindingProvider) port;

        // Crear mapa para headers HTTP personalizados
        Map<String, List<String>> httpHeaders = new HashMap<>();
        httpHeaders.put("Authorization", Collections.singletonList(token));  // Agregar el token
        httpHeaders.put("User-Agent", Collections.singletonList("MiClienteSOAP/1.0"));  // Cambiar el User-Agent
        httpHeaders.put("Host", Collections.singletonList("cfdidescargamasivasolicitud.clouda.sat.gob.mx"));
        httpHeaders.put("Connection", Collections.singletonList("keep-alive"));
        httpHeaders.put("Accept-Encoding", Collections.singletonList("gzip, deflate"));

        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);

        // Crear la solicitud
        SolicitudDescargaMasivaTercero solicitud = new SolicitudDescargaMasivaTercero();

        armarSolicitud(certificado, llave, inicio, fin, rfc, solicitud);

        // Llamar al servicio web y obtener la respuesta
        RespuestaSolicitudDescMasTercero response = port.solicitaDescarga(solicitud);

        // Procesar la respuesta
        return Map.of(
                "Estatus", response.getCodEstatus(),
                "Mensaje", response.getMensaje(),
                "IdSolicitud", response.getIdSolicitud() == null ? "null" : response.getIdSolicitud(),
                "Token", token
        );
    }

    /**
     * Se encarga de armar la solicitud para indicarle al SAT que debe contener el siguiente conjunto de CFDI's a descargar.
     * @param certificado Certificado del solicitante.
     * @param llave Llave Privada del solicitante.
     * @param inicio Fecha desde la que se consultaran los CFDIs.
     * @param fin Fecha hasta la que se consultaran los CFDIs.
     * @param rfc RFC del solicitante.
     * @param solicitud Es el objeto que funje como cliente y manda las solicitudes SOAP.
     * @throws Exception
     */
    private static void armarSolicitud(X509Certificate certificado, PrivateKey llave, LocalDate inicio, LocalDate fin,
                                       String rfc, SolicitudDescargaMasivaTercero solicitud) throws Exception {
        ArrayOfString arrayOfRfcReceptores = new ArrayOfString();
        arrayOfRfcReceptores.getRfcReceptor().add(rfc);
        solicitud.setRfcSolicitante(rfc);
        solicitud.setRfcEmisor("");
        solicitud.setRfcReceptores(arrayOfRfcReceptores);
        solicitud.setTipoSolicitud(TipoDescargaMasivaTerceros.CFDI);
        solicitud.setTipoComprobante(null);
        solicitud.setEstadoComprobante(null);
        GregorianCalendar fechaInicio = new GregorianCalendar(inicio.getYear(), inicio.getMonthValue() - 1, inicio.getDayOfMonth());
        GregorianCalendar fechaFin = new GregorianCalendar(fin.getYear(), fin.getMonthValue() - 1, fin.getDayOfMonth());
        XMLGregorianCalendar xmlFechaInicio = DatatypeFactory.newInstance().newXMLGregorianCalendar(fechaInicio);
        XMLGregorianCalendar xmlFechaFin = DatatypeFactory.newInstance().newXMLGregorianCalendar(fechaFin);
        solicitud.setFechaInicial(xmlFechaInicio);
        solicitud.setFechaFinal(xmlFechaFin);

        SignatureType sigTp = new SignatureType();
        SignedInfoType sigInfTp = new SignedInfoType();
        CanonicalizationMethodType canMeTp = new CanonicalizationMethodType();
        canMeTp.setAlgorithm("http://www.w3.org/2001/10/xml-exc-c14n#");
        SignatureMethodType sigMTp = new SignatureMethodType();
        sigMTp.setAlgorithm("http://www.w3.org/2000/09/xmldsig#rsa-sha1");
        ReferenceType refTp = new ReferenceType();
        ArrayOfTransformType arryTrTp = new ArrayOfTransformType();
        TransformType trTp = new TransformType();
        trTp.setAlgorithm("http://www.w3.org/2001/10/xml-exc-c14n#");
        arryTrTp.getTransform().add(trTp);
        DigestMethodType digMtTp = new DigestMethodType();
        digMtTp.setAlgorithm("http://www.w3.org/2000/09/xmldsig#sha1");
        String digVal = "<SolicitaDescarga" +
                "xmlns=\"http://DescargaMasivaTerceros.sat.gob.mx\"" +
                "xmlns:ns2=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<solicitud FechaInicial=\"" + solicitud.getFechaInicial() +"\" FechaFinal=\"" + solicitud.getFechaFinal() + "\"" +
                "RfcEmisor=\"" + solicitud.getRfcEmisor() +"\" RfcSolicitante=\"" + solicitud.getRfcSolicitante() +
                "\" TipoSolicitud=\"" + solicitud.getTipoSolicitud() + "\">" +
                "<RfcReceptores>" +
                "<RfcReceptor>" + solicitud.getRfcReceptores().getRfcReceptor() + "</RfcReceptor>" +
                "</RfcReceptores>";
        byte[] digestSinFormato = FormatearEFirma.sha1Digest(digVal);

        refTp.setURI("#_0");
        refTp.setTransforms(arryTrTp);
        refTp.setDigestMethod(digMtTp);
        refTp.setDigestValue(digestSinFormato);
        sigInfTp.setCanonicalizationMethod(canMeTp);
        sigInfTp.setSignatureMethod(sigMTp);
        sigInfTp.setReference(refTp);
        sigTp.setSignedInfo(sigInfTp);
        String sigVal = "<ns2:SignedInfo xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" +
                "<ns2:CanonicalizationMethod Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></ns2:CanonicalizationMethod>" +
                "<ns2:SignatureMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#rsa-sha1\"></ns2:SignatureMethod>\"" +
                "<ns2:Reference URI=\"#_0\"><ns2:Transforms>" +
                "<ns2:Transform Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></ns2:Transform>" +
                "</ns2:Transforms>" +
                "<ns2:DigestMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#sha1\"><ns2:DigestMethod>" +
                "<ns2:DigestValue>" + Base64.getEncoder().encodeToString(digestSinFormato) + "</ns2:DigestValue>" +
                "</ns2:Reference></ns2:SignedInfo>";

        sigTp.setSignatureValue(FormatearEFirma.firm(sigVal, llave));

        ObjectFactory factory = new ObjectFactory();
        KeyInfoType keyInfo = factory.createKeyInfoType();
        X509DataType x509Data = factory.createX509DataType();
        x509Data.setX509Certificate(certificado.getEncoded());
        X509IssuerSerialType x509IssSrl = factory.createX509IssuerSerialType();
        x509IssSrl.setX509IssuerName(certificado.getIssuerX500Principal().getName());
        x509IssSrl.setX509SerialNumber(certificado.getSerialNumber());
        x509Data.setX509IssuerSerial(x509IssSrl);

        JAXBElement<X509DataType> x509Element = factory.createKeyInfoTypeX509Data(x509Data);
        sigTp.setKeyInfo(keyInfo);
        keyInfo.getContent().add(x509Element);
        sigTp.setKeyInfo(keyInfo);
        solicitud.setSignature(sigTp);
    }

}