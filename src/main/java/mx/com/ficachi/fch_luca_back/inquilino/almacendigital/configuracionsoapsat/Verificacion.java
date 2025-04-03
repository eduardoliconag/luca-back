package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

//import com.sat.ws.check.*;
import jakarta.xml.bind.JAXBElement;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Base64;

public class Verificacion {

//    public static void armarVerificacion(X509Certificate certificado, PrivateKey llave, String idSolicitud, String rfc, VerificaSolicitudDescargaMasivaTercero verificacion) throws Exception {
//        verificacion.setIdSolicitud(idSolicitud);
//        verificacion.setRfcSolicitante(rfc);
//
//        SignatureType sigTp = new SignatureType();
//        SignedInfoType sigInfTp = new SignedInfoType();
//        CanonicalizationMethodType canMeTp = new CanonicalizationMethodType();
//        canMeTp.setAlgorithm("http://www.w3.org/2001/10/xml-exc-c14n#");
//        SignatureMethodType sigMTp = new SignatureMethodType();
//        sigMTp.setAlgorithm("http://www.w3.org/2000/09/xmldsig#rsa-sha1");
//        ReferenceType refTp = new ReferenceType();
//        ArrayOfTransformType arryTrTp = new ArrayOfTransformType();
//        TransformType trTp = new TransformType();
//        trTp.setAlgorithm("http://www.w3.org/2001/10/xml-exc-c14n#");
//        arryTrTp.getTransform().add(trTp);
//        DigestMethodType digMtTp = new DigestMethodType();
//        digMtTp.setAlgorithm("http://www.w3.org/2000/09/xmldsig#sha1");
//        String digVal = "<";
//        byte[] digestSinFormato = FormatearEFirma.sha1Digest(digVal);
//
//        refTp.setURI("#_0");
//        refTp.setTransforms(arryTrTp);
//        refTp.setDigestMethod(digMtTp);
//        refTp.setDigestValue(digestSinFormato);
//        sigInfTp.setCanonicalizationMethod(canMeTp);
//        sigInfTp.setSignatureMethod(sigMTp);
//        sigInfTp.setReference(refTp);
//        sigTp.setSignedInfo(sigInfTp);
//        String sigVal = "<ns2:SignedInfo xmlns=\"http://www.w3.org/2000/09/xmldsig#\">" +
//                "<ns2:CanonicalizationMethod Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></ns2:CanonicalizationMethod>" +
//                "<ns2:SignatureMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#rsa-sha1\"></ns2:SignatureMethod>\"" +
//                "<ns2:Reference URI=\"#_0\"><ns2:Transforms>" +
//                "<ns2:Transform Algorithm=\"http://www.w3.org/2001/10/xml-exc-c14n#\"></ns2:Transform>" +
//                "</ns2:Transforms>" +
//                "<ns2:DigestMethod Algorithm=\"http://www.w3.org/2000/09/xmldsig#sha1\"><ns2:DigestMethod>" +
//                "<ns2:DigestValue>" + Base64.getEncoder().encodeToString(digestSinFormato) + "</ns2:DigestValue>" +
//                "</ns2:Reference></ns2:SignedInfo>";
//
//        sigTp.setSignatureValue(FormatearEFirma.firm(sigVal, llave));
//
//        ObjectFactory factory = new ObjectFactory();
//        KeyInfoType keyInfo = factory.createKeyInfoType();
//        X509DataType x509Data = factory.createX509DataType();
//        x509Data.setX509Certificate(certificado.getEncoded());
//        X509IssuerSerialType x509IssSrl = factory.createX509IssuerSerialType();
//        x509IssSrl.setX509IssuerName(certificado.getIssuerX500Principal().getName());
//        x509IssSrl.setX509SerialNumber(certificado.getSerialNumber());
//        x509Data.setX509IssuerSerial(x509IssSrl);
//
//        JAXBElement<X509DataType> x509Element = factory.createKeyInfoTypeX509Data(x509Data);
//        sigTp.setKeyInfo(keyInfo);
//        keyInfo.getContent().add(x509Element);
//        sigTp.setKeyInfo(keyInfo);
//        verificacion.setSignature(sigTp);
//    }

}