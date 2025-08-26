package mx.com.ficachi.fch_luca_back.configuration;

import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;

import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class SessionNotifier {

    private final SimpMessagingTemplate template;
    private final SimpUserRegistry userRegistry;
    private static final String CHANNEL = "/queue/session-notify";

    public SessionNotifier(SimpMessagingTemplate template, SimpUserRegistry userRegistry) {
        this.template = template;
        this.userRegistry = userRegistry;
    }

    /**
     * Notifica a la sesión principal que se ha detectado otra sesion abierta para comenzar el contador de decisión
     * @param correo el correo del usuario al que se le notificará
     * @param uuidActual el id de la sesión principal a la cual se le notificará
     * @param infoB información adicional de la cuenta secundaria
     */
    public void notificarOtraSesion (String correo, String uuidActual, Map<String, Object> infoB) {
        String principalActual = correo + uuidActual;

        for(SimpUser user : userRegistry.getUsers()) {
            String principalName = user.getName();
            if (principalName.startsWith(correo)
                    && !principalName.equals(principalActual)) {
                template.convertAndSendToUser(
                        principalName,
                        CHANNEL,
                        Map.of(
                                "type", "Segunda Sesion Detectada",
                                "fromUuid", uuidActual,
                                "ts", System.currentTimeMillis(),
                                "data", infoB
                        )
                );
            }
        }
    }

    /**
     * Notifica al cliente que la sesion debe ser cerrada
     * @param correo email del usuario
     * @param uuidDestino el uuid de la sesion a cerrar
     */
    public void notificarCierreSesionEspecifica(String correo, String uuidDestino) {
        String principalDestino = correo + uuidDestino;
        template.convertAndSendToUser(
                principalDestino,
                CHANNEL,
                Map.of("type","FORCE_LOGOUT", CADENA_UUID, uuidDestino,"ts", System.currentTimeMillis())
        );
    }

    public void notificarTiempoDeGracia(String correo, String uuidDestino) {
        String principalDestino = correo + uuidDestino;
        template.convertAndSendToUser(
                principalDestino,
                CHANNEL,
                Map.of("type","Tiempo de Gracia Iniciado", CADENA_UUID, uuidDestino,"ts", TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION)
        );
    }
}
