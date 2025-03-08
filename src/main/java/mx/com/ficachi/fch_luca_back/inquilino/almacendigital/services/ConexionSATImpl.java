package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.sat.ws.auth.*;
import com.sat.ws.check.*;
import com.sat.ws.request.*;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import jakarta.xml.ws.handler.MessageContext;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Solicitud;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.Verificacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import org.springframework.stereotype.Service;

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

        Solicitud.armarSolicitud(certificado, llave, inicio, fin, rfc, solicitud);

        // Llamar al servicio web y obtener la respuesta
        RespuestaSolicitudDescMasTercero response = port.solicitaDescarga(solicitud);

        // Procesar la respuesta
        return Map.of(
                "Estatus", response.getCodEstatus(),
                "Mensaje", response.getMensaje(),
                "IdSolicitud", response.getIdSolicitud() == null ? "null" : response.getIdSolicitud()
        );
    }

    @Override
    public Map<String, Object> hacerVerificacion(X509Certificate certificado, PrivateKey llave, String idSolicitud,
                                                 String token, String rfc) throws Exception {
        VerificaSolicitudDescargaService service = new VerificaSolicitudDescargaService();
        IVerificaSolicitudDescargaService port = service.getBasicHttpBindingIVerificaSolicitudDescargaService();

        BindingProvider bindingProvider = (BindingProvider) port;
        Map<String, List<String>> httpHeaders = new HashMap<>();
        httpHeaders.put("Authorization", Collections.singletonList(token));
        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);
        VerificaSolicitudDescargaMasivaTercero verificacion = new VerificaSolicitudDescargaMasivaTercero();

        Verificacion.armarVerificacion(certificado, llave, idSolicitud, rfc, verificacion);

        RespuestaVerificaSolicitudDescMasTercero response = port.verificaSolicitudDescarga(verificacion);
        return Map.of(
                "Estatus", response.getCodEstatus() == null ? "null" : response.getCodEstatus(),
                "Estado", response.getEstadoSolicitud(),
                "CodigoEstado", response.getCodigoEstadoSolicitud() == null ? "null" : response.getCodigoEstadoSolicitud(),
                "NumCFDIs", response.getNumeroCFDIs(),
                "Mensaje", response.getMensaje() == null ? "null" : response.getMensaje()
        );
    }

}