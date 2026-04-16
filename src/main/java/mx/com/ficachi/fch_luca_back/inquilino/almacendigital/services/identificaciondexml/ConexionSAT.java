package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.SolicitudCrearBotDTO;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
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

    Map<String, Object> validacionesBot(boolean isZIP);

    Map<String, Object> botPortalSAT(String rutaCert, String rutaKey, SolicitudCrearBotDTO solicitud);

    Map<String, Object> detenerBot();

    Map<String, Object> buscarCredenciales(Integer idEmpresa, String rfcEmpresa);

    Map<String, Object> subirCredenciales(InputStream llave, InputStream certificado, Integer idEmpresa, String rfcEmpresa) throws IOException;

    Map<String, Object> existeMensajeErrorBot(String month,  String year);

    Map<String, Object> existeResultado(boolean resultsByEndProcess);

    Map<String, Object> eliminarResultados();

    Map<String, Object> seguirProceso(boolean isDescarga);

    Map<String, Object> detenerHiloPorId();

    Map<String, Object> obtenerResultadosHilos();

    byte[] downloadCFDIS(List<File> cfdis);

    List<File> obtenerArchivosDesdeCarpeta(File carpeta);
}