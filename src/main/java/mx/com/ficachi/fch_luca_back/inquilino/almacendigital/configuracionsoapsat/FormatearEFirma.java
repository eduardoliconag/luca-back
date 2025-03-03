package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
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

}