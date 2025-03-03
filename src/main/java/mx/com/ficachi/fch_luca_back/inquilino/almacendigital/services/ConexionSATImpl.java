package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.sat.ws.Autenticacion;
import com.sat.ws.IAutenticacion;
import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.configuracionsoapsat.WSSecurityHandler;
import org.springframework.stereotype.Service;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        return port.autentica();
    }

    @Override
    public Map<String, Object> solicitudes() {
        return Map.of();
    }
}