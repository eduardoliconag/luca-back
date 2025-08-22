package mx.com.ficachi.fch_luca_back.configuration;

import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;


// WsAuthChannelInterceptor.java
@Component
public class WsAuthChannelInterceptor implements ChannelInterceptor {

    @Autowired private SessionService sessionServ;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor acc = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (acc == null) return message;

        if (StompCommand.CONNECT.equals(acc.getCommand())) {
            Map<String, Object> attrs = acc.getSessionAttributes();
            if (attrs == null) {
                throw new IllegalArgumentException("WS CONNECT sin atributos de sesión");
            }

            String tokenMain   = (String) attrs.get("TOKEN_MAIN");
            String tokenFusion = (String) attrs.get("TOKEN_FUSION");
            String uuid        = (String) attrs.get("UUID");
            String correo      = (String) attrs.get("CORREO");

            // Validaciones mínimas
            if (tokenMain == null || tokenFusion == null || uuid == null) {
                throw new IllegalArgumentException("WS CONNECT: cookies faltantes");
            }
            if (correo == null) {
                // Deriva por si no lo guardaste en el handshake
                correo = TokenJwtConfig.getUsernameFromToken(tokenMain);
            }
            if (correo == null) {
                throw new IllegalArgumentException("WS CONNECT: no se pudo derivar el correo");
            }

            // Validación contra Redis (tu patrón es correo + uuid)
            boolean existe = sessionServ.isFusionLoggedIn(correo + uuid);
            String fusionRedis = sessionServ.getFusionToken(correo + uuid);

            boolean ok = existe && tokenFusion.equals(fusionRedis);
            if (!ok) {
                throw new IllegalArgumentException("WS CONNECT no autorizado");
            }

            // Fijamos Principal único por sesión => "correo|uuid"
            String principalName = correo + uuid;
            Authentication auth = new UsernamePasswordAuthenticationToken(principalName, null, List.of());
            acc.setUser(auth);
        }
        return message;
    }
}

