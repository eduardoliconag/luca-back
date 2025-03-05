package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConfigurationException;
import java.security.*;
import java.util.Map;

@Service
public interface ConexionSAT {

    String obtenerToken(String certificado, PrivateKey llave);

    Map<String, Object> hacerSolicitud(String certificado, PrivateKey llave, String token, String rfc) throws DatatypeConfigurationException;

}