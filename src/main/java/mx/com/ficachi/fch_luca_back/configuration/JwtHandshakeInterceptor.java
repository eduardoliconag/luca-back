package mx.com.ficachi.fch_luca_back.configuration;

import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private SessionService sessionServ;

    @Override
    public boolean beforeHandshake(ServerHttpRequest req, ServerHttpResponse res,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (req instanceof ServletServerHttpRequest httpReq) {
            HttpServletRequest servletReq = httpReq.getServletRequest();

            // Usamos tus métodos existentes:
            String tokenMain   = SessionService.getCookieValue(servletReq, TOKEN_MAIN);
            String tokenFusion = SessionService.getCookieValue(servletReq, TOKEN_FUSION);
            String uuid        = SessionService.getCookieValue(servletReq, CADENA_UUID); // tu nombre real de cookie UUID

            // Si quieres, derivamos el correo del main
            String correo = null;
            if (tokenMain != null) {
                correo = TokenJwtConfig.getUsernameFromToken(tokenMain);

            }

            // Guardamos t0do lo necesario para el ChannelInterceptor:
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
