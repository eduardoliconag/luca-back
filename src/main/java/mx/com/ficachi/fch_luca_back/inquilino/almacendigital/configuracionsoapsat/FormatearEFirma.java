package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import java.io.ByteArrayInputStream;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.Base64;

public class FormatearEFirma {

    private FormatearEFirma() {}

    /**
     * Carga el certificado .cer y lo convierte a Base64.
     */
    public static String loadCertificateBase64(byte[] certBytes) throws CertificateException {
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        Certificate cert = certFactory.generateCertificate(new ByteArrayInputStream(certBytes));
        return Base64.getEncoder().encodeToString(cert.getEncoded());
    }

    /**
     * Convertimos la cadena recibida a un cifrado SHA-1 (Debe convertirse a una cadena Base 64 para usarlo correctamente).
     * @param input - Cadena a modificar.
     */
    public static byte[] sha1Digest(String input) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        digest.reset();
        digest.update(input.getBytes());
        return digest.digest();
    }

    /**
     * Se encarga de crear una firma SHA1WithRSA haciendo uso de las etiquetas dentro de SignedInfo para validar que el
     * contenido que recibe SAT es correcto y no sufrio cambios.
     * @param sourceData Cadena que contiene las etiquesta SignedInfo.
     * @param privateKey LLave Privada para autenticar la cadena.
     */
    public static byte[] firm(String sourceData, PrivateKey privateKey) throws
            NoSuchAlgorithmException,
            InvalidKeyException,
            SignatureException {
        Signature sig = Signature.getInstance("SHA1WithRSA");
        sig.initSign(privateKey);
        sig.update(sourceData.getBytes());

        return sig.sign();
    }

}