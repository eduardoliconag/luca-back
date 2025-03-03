package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.CertificateException;
import java.util.Map;

@Service
public interface ConexionSAT {

    String obtenerToken(InputStream certPFX, InputStream certPFXAux, char[] psw) throws UnrecoverableKeyException, CertificateException,
            KeyStoreException, IOException, NoSuchAlgorithmException, SignatureException, InvalidKeyException;

    Map<String, Object> solicitudes();

}