package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.sat.ws.auth.Autenticacion;
import com.sat.ws.auth.IAutenticacion;
import com.sat.ws.request.*;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import jakarta.xml.ws.handler.MessageContext;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.security.PrivateKey;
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

    @Override
    public Map<String, Object> hacerSolicitud(String certificado, PrivateKey llave, String token, String rfc)
            throws DatatypeConfigurationException {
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

// Asignar los headers al contexto de la solicitud
        bindingProvider.getRequestContext().put(MessageContext.HTTP_REQUEST_HEADERS, httpHeaders);

// Mostrar la solicitud para debug
        System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");

// Enviar solicitud
// Aquí va tu lógica para enviar la solicitud...


        ArrayOfString arrayOfRfcReceptores = new ArrayOfString();
        arrayOfRfcReceptores.getRfcReceptor().add(rfc);
        // Crear la solicitud
        SolicitudDescargaMasivaTercero solicitud = new SolicitudDescargaMasivaTercero();
        solicitud.setRfcSolicitante(rfc);
        solicitud.setRfcEmisor("");
        solicitud.setRfcReceptores(arrayOfRfcReceptores);
        solicitud.setTipoSolicitud(TipoDescargaMasivaTerceros.CFDI);
        solicitud.setTipoComprobante(null);
        solicitud.setEstadoComprobante(null);

        // Establecer fechas en formato XMLGregorianCalendar
        GregorianCalendar fechaInicio = new GregorianCalendar(2025, 0, 1);  // 1 de enero de 2025
        GregorianCalendar fechaFin = new GregorianCalendar(2025, 0, 31);    // 31 de enero de 2025
        XMLGregorianCalendar xmlFechaInicio = DatatypeFactory.newInstance().newXMLGregorianCalendar(fechaInicio);
        XMLGregorianCalendar xmlFechaFin = DatatypeFactory.newInstance().newXMLGregorianCalendar(fechaFin);
        solicitud.setFechaInicial(xmlFechaInicio);
        solicitud.setFechaFinal(xmlFechaFin);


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


}