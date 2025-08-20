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
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static org.springframework.web.util.WebUtils.getCookie;

/**
 * Filtro para gestionar el contexto del tenant, aquí pasan todas las solicitudes con excepción del login.
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    static Logger logger = Logger.getLogger(TenantFilter.class.getName());

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws  java.io.IOException {

        try {
            String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Obtenemos la cabecera que almacena el token de autentación de la solicitud.

            String uri = request.getRequestURI();

            // Endpoints públicos sin autenticación
            if (uri.contains("/ws")  || uri.contains("/forgot-password") || uri.contains("/validation-code")) {
                filterChain.doFilter(request, response);
                return;
            }
            if(uri.contains("/reset-password")) {
                String tokenRecuperacion = SessionService.getCookieValue(request, TOKEN_RECUPERACION);
                TenantContext.setCurrentUser(tokenRecuperacion);
                filterChain.doFilter(request, response);
                return;
            }

            Cookie cookie = getCookie(request, TOKEN_MAIN);
            if (cookie == null) {
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
                return;
            }
            String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Recortamos la cabecera para extraer el token.
//            asignarCorreoDelUsuarioActual(request.getRequestURI(), cookie.getValue());
            asignarCorreoDelUsuarioActual(request.getRequestURI(), token);

            if(!request.getRequestURI().contains("/token/generar")){ // Validación para saber si la Última solicitud fue hecha por una interacción del usuario.
                TenantContext.setCurrentInteraction(true);
            }

            asignarTenantDelUsuarioActual();
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ocurrió un error al " +
                    "validar la solicitud." + e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * Se encarga de avisarle a TennatContext cual es el Tenant que esta usando la solicitud actual.
     */
    private static void asignarTenantDelUsuarioActual() {
        if (TenantContext.getListaDeConexiones().get(TenantContext.getCurrentUser()) == null) {

            logger.log(Level.INFO, TENANTCONTEXT_DEFAULT);
            TenantContext.setCurrentInteraction(true);
            TenantContext.setCurrentTenant(TENANTCONTEXT_GENERALDB);
        } else {
            logger.log(Level.INFO, TENANTCONTEXT_LISTADO);
            TenantContext.setCurrentTenant(TenantContext.getListaDeConexiones().get(
                    TenantContext.getCurrentUser()).toString());
        }
    }

    /**
     * Se encarga de avisarle a TenantContext cual es el correo de quien envio la solicitud.
     * @param url Dirección del End-Point al que se dirige la solicitud.
     * @param token Cadena que contiene un token especial para cuando la solicitud es de reconexión.
     */
    private static void asignarCorreoDelUsuarioActual(String url, String token) {
        if(url.contains("reconexion")){
            logger.log(Level.INFO, TENANTCONTEXT_RECONEXION);
            int firstAt = token.indexOf(CARACTER_ARROBA);
            int secondAt = token.indexOf(CARACTER_ARROBA, firstAt + 1);

            TenantContext.setCurrentUserByCorreo(token.substring(0, secondAt));
        } else {
            if(url.contains("/token/generar")){
                logger.log(Level.INFO, TENANTCONTEXT_AUTOMATICA);
            } else {
                logger.log(Level.INFO, TENANTCONTEXT_USUARIO);
            }
            TenantContext.setCurrentUser(token);
        }
    }

    /**
     * Método para enviar una respuesta de error en formato JSON.
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setStatus(statusCode);
        response.setContentType(TIPODECONTENIDO_JSON);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{ \"error\": \"" + message + "\" }");
    }

}