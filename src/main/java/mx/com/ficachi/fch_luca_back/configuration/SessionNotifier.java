package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SessionNotifier {

    private final SimpMessagingTemplate template;
    private final SimpUserRegistry userRegistry;

    public SessionNotifier(SimpMessagingTemplate template, SimpUserRegistry userRegistry) {
        this.template = template;
        this.userRegistry = userRegistry;
    }

    public void notificarOtraSesion (String correo, String uuidActual, Map<String, Object> infoB) {
        String principalActual = correo + uuidActual;

        for(SimpUser user : userRegistry.getUsers()) {
            String principalName = user.getName();
            if (principalName != null
                    && principalName.startsWith(correo)
                    && !principalName.equals(principalActual)) {
                template.convertAndSendToUser(
                        principalName,
                        "/queue/session-notify",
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

    public void notificarCierreSesionEspecifica(String correo, String uuidDestino) {
        String principalDestino = correo + "|" + uuidDestino;
        template.convertAndSendToUser(
                principalDestino,
                "/queue/session-notify",
                Map.of("type","FORCE_LOGOUT","uuid", uuidDestino,"ts", System.currentTimeMillis())
        );
    }

    public void notificarPreferida(String correo, String uuidDestino) {
        String principalDestino = correo + "|" + uuidDestino;
        template.convertAndSendToUser(
                principalDestino,
                "/queue/session-notify",
                Map.of("type","SESSION_PREFERRED","uuid", uuidDestino,"ts", System.currentTimeMillis())
        );
    }


}
