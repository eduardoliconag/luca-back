package mx.com.ficachi.fch_luca_back.configuration;

import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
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

@Component
public class WsAuthChannelInterceptor implements ChannelInterceptor {

    private final SessionService sessionServ;

    public WsAuthChannelInterceptor(SessionService sessionServ) {
        this.sessionServ = sessionServ;
    }

    /**
     * Intercepta y valida los mensajes WebSocket antes de que sean enviados.
     * Se ejecuta para cada mensaje WebSocket, pero principalmente maneja la conexión inicial (CONNECT).
     *
     * @param message El mensaje WebSocket que está siendo procesado
     * @param channel El canal por donde se envía el mensaje
     * @return El mensaje original o modificado
     * @throws IllegalArgumentException Si la validación de autenticación falla
     * Flujo de ejecución:
     * 1. Obtiene los encabezados STOMP del mensaje
     * 2. Si es un comando CONNECT:
     *    a. Valída que existan los atributos de sesión necesarios
     *    b. Extrae tokens y UUID de los atributos de sesión
     *    c. Valída que los tokens requeridos no sean nulos
     *    d. Si el correo no está en los atributos, intenta extraerlo del token JWT
     *    e. Verifica en Redis si la sesión es válida comparando el token de fusión
     *    f. Si los datos son válidos, establece la autenticación del usuario con el formato "correo|uuid"
     * 3. Retorna el mensaje para continuar el flujo
     * Atributos de sesión esperados:
     * - TOKEN_MAIN: Token JWT principal
     * - TOKEN_FUSION: Token de sesión de fusión
     * - UUID: Identificador único de sesión
     * - CORREO: (Opcional) Correo del usuario, se puede derivar del TOKEN_MAIN
     *
     * @throws IllegalArgumentException Se lanza cuando:
     *    - No hay atributos de sesión
     *    - Faltan cookies requeridas
     *    - No se puede derivar el correo del token
     *    - La validación contra Redis falla
     */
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

