package mx.com.ficachi.fch_luca_back.configuration;

import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    /**
     * Intercepta la solicitud de handshake WebSocket y extrae tokens de autenticación/identificación.
     * Este metodo se ejecuta antes de que se complete el handshake WebSocket.
     *
     * @param req La solicitud HTTP del servidor
     * @param res La respuesta HTTP del servidor
     * @param wsHandler El manejador WebSocket
     * @param attributes Atributos de la sesión WebSocket que se pueden usar para pasar datos al manejador WebSocket
     * @return true para continuar con el handshake, false para rechazarlo
     * Este metodo realiza las siguientes operaciones:
     * 1. Extrae las siguientes cookies de la solicitud HTTP:
     *    - TOKEN_MAIN: Token principal de autenticación
     *    - TOKEN_FUSION: Token secundario para autenticación de fusión
     *    - UUID: Identificador único de sesión
     * 2. Si TOKEN_MAIN está presente, extrae el correo electrónico (nombre de usuario) del token JWT
     * 3. Almacena todos los valores extraídos en los atributos de la sesión WebSocket para su uso posterior
     * Los atributos almacenados pueden ser accedidos en los componentes de manejo de mensajes WebSocket usando:
     * - "TOKEN_MAIN": El token de autenticación principal
     * - "TOKEN_FUSION": El token de autenticación de fusión
     * - "UUID": El identificador único de sesión
     * - "CORREO": El correo electrónico del usuario (si está disponible en TOKEN_MAIN)
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest req, ServerHttpResponse res,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (req instanceof ServletServerHttpRequest httpReq) {
            HttpServletRequest servletReq = httpReq.getServletRequest();

            String tokenMain   = SessionService.getCookieValue(servletReq, TOKEN_MAIN);
            String tokenFusion = SessionService.getCookieValue(servletReq, TOKEN_FUSION);
            String uuid        = SessionService.getCookieValue(servletReq, CADENA_UUID); // tu nombre real de cookie UUID

            String correo = null;
            if (tokenMain != null) {
                correo = TokenJwtConfig.getUsernameFromToken(tokenMain);


            }
            attributes.put("TOKEN_MAIN",   tokenMain);
            attributes.put("TOKEN_FUSION", tokenFusion);
            attributes.put("UUID",         uuid);
            attributes.put("CORREO",       correo);
        }
        return true;
    }

    /**
     * Está vacío, no hace nada.
     */
    @Override
    public void afterHandshake(@NotNull ServerHttpRequest req, @NotNull ServerHttpResponse res,
                               @NotNull WebSocketHandler wsHandler, Exception ex) {
        // este metodo es opcional
    }
}
