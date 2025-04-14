package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.security.*;
import java.security.cert.X509Certificate;
import java.time.LocalDate;
import java.util.Map;

@Service
public interface ConexionSAT {

//    String obtenerToken(String certificado, PrivateKey llave);
//
//    Map<String, Object> hacerSolicitud(X509Certificate certificado, PrivateKey llave, LocalDate inicio, LocalDate fin, String token, String rfc) throws Exception;
//
//    Map<String, Object> hacerVerificacion(X509Certificate certificado, PrivateKey llave, String idSolicitud, String token, String rfc) throws Exception;
//
//    Map<String, Object> hacerDescarga(X509Certificate certificado, PrivateKey llave, String idPaquete, String token, String rfc) throws Exception;

    Map<String, Object> validacionesBot();

    Map<String, Object> botPortalSAT(String rutaCert, String rutaKey, SolicitudCrearBotDTO solicitud, String rfc);

    Map<String, Object> detenerBot();

    Map<String, Object> buscarCredenciales();

    Map<String, Object> subirCredenciales(InputStream llave, InputStream certificado) throws IOException;

    Map<String, Object> existeMensajeErrorBot(String month,  String year);

    Map<String, Object> existeResultado();

    Map<String, Object> seguirProceso(boolean isDescarga);

    Map<String, Object> detenerHiloPorId();
}