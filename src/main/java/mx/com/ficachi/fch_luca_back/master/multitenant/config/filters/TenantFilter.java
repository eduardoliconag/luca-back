package mx.com.ficachi.fch_luca_back.master.multitenant.config.filters;


import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext.getCurrentUser;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static org.springframework.web.util.WebUtils.getCookie;

/**
 * Filtro para gestionar el contexto del tenant, aquí pasan todas las solicitudes con excepción del login.
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    static Logger log = Logger.getLogger(TenantFilter.class.getName());

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws  java.io.IOException {
        try {
            String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Obtenemos la cabecera que almacena el token de autenticación de la solicitud.

            String uri = request.getRequestURI();
            if(uri.contains("/reset-password")) {
                String tokenRecuperacion = SessionService.getCookieValue(request, TOKEN_RECUPERACION);
                TenantContext.setCurrentUser(tokenRecuperacion);
                filterChain.doFilter(request, response);
                return;
            }
            // Endpoints públicos sin autenticación
            if (endpointPublico(uri)) {
                filterChain.doFilter(request, response);
                return;
            }

            Cookie cookie = getCookie(request, TOKEN_TEMPORAL);
            if (cookie == null) {
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
                return;
            }

            // Si no hay cabecera Authorization, no intentar extraer token (evita NPE y sesión con token equivocado)
            if (header == null || header.isBlank()) {
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Falta el token de autorización (Bearer). Inicie sesión de nuevo.");
                return;
            }
            String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Recortamos la cabecera para extraer el token.
            asignarCorreoDelUsuarioActual(request.getRequestURI(), token);

            asignarTenantDelUsuarioActual(uri);
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.log(Level.SEVERE, e.getMessage(), e);
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ocurrió un error al " +
                    "validar la solicitud." + e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    private boolean endpointPublico(String uri){
        return uri.contains("/ws")
                || uri.contains("/forgot-password")
                || uri.contains("/validation-code")
                || uri.contains("/inactividad")
                || uri.contains("/sesion-activa");
    }

    /**
     * Se encarga de avisarle a TenatContext cual es el Tenant que está usando la solicitud actual.
     */
    private static void asignarTenantDelUsuarioActual(String uri) {
        Map<String, String> conexiones = TenantContext.getListaDeConexiones();
        String usuario = getCurrentUser();

        if(conexiones == null || usuario == null) {
            log.log(Level.INFO, TENANTCONTEXT_DEFAULT);
            TenantContext.setCurrentInteraction(true);
            TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
            return;
        }

        String tenant = conexiones.get(usuario);

        if (tenant == null) {
            log.log(Level.INFO, TENANTCONTEXT_DEFAULT);
            TenantContext.setCurrentInteraction(true);
            TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
            return;
        }

        log.log(Level.INFO, TENANTCONTEXT_LISTADO);
        TenantContext.setCurrentTenant(tenant);

    }

    /**
     * Se encarga de avisarle a TenantContext cuál es el correo de quien envío la solicitud.
     * @param url Dirección del End-Point al que se dirige la solicitud.
     * @param token Cadena que contiene un token especial para cuando la solicitud es de reconexión.
     */
    private static void asignarCorreoDelUsuarioActual(String url, String token) {
        if(url.contains("reconexion")){
            log.log(Level.INFO, TENANTCONTEXT_RECONEXION);
            int firstAt = token.indexOf(CARACTER_ARROBA);
            int secondAt = token.indexOf(CARACTER_ARROBA, firstAt + 1);
            TenantContext.setCurrentUserByCorreo(token.substring(0, secondAt));
            return;
        }

        log.log(Level.INFO, TENANTCONTEXT_USUARIO);
        TenantContext.setCurrentUser(token);
    }

    /**
     * Method para enviar una respuesta de error en formato JSON.
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setStatus(statusCode);
        response.setContentType(TIPODECONTENIDO_JSON);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{ \"error\": \"" + message + "\" }");
    }

}