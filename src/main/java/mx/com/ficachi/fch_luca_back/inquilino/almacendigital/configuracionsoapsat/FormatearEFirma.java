package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import java.io.ByteArrayInputStream;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class FormatearEFirma {

    /**
     * Carga el certificado .cer y lo convierte a Base64.
     */
    public static String loadCertificateBase64(byte[] certBytes) throws Exception {
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        Certificate cert = certFactory.generateCertificate(new ByteArrayInputStream(certBytes));
        return Base64.getEncoder().encodeToString(cert.getEncoded());
    }

    /**
     * Carga la llave privada desde un archivo .pfx o .p12 (PKCS12).
     */
    public static PrivateKey loadPrivateKey(byte[] llave, String password) throws Exception {
        String pem = new String(llave)
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", ""); // Eliminar espacios y saltos de línea

        byte[] keyBytes = Base64.getDecoder().decode(pem); // Decodificar Base64
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * Convertimos la cadena recibida a un cifrado SHA-1 (Debe convertirse a una cadena Base 64 para usarlo correctamente).
     * @param input - Cadena a modificar.
     */
    public static byte[] sha1Digest(String input) throws Exception {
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