package mx.com.ficachi.fch_luca_back.master.multitenant.config.filters;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro para gestionar el contexto del tenant, aquí pasan todas las solicitudes con excepción del login.
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, java.io.IOException {

        try {
            String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Obtenemos la cabecera que almacena el token de autentación de la solicitud.

            if (header == null || !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)) { // Validamos que exista y que sea de tipo bearer.
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token no proporcionado o inválido.");
                return;
            }

            String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Recortamos la cabecera para extraer el token.


            if (token.trim().isEmpty()) { // Validamos que el token no este vacio.
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token vacío o inválido.");
                return;
            }

            asignarCorreoDelUsuarioActual(request.getRequestURI(), token);

            if(!request.getRequestURI().contains("/token/generar")){ // Validación para saber si la ultima solicitud fue hecha por una interacción del usuario.
                TenantContext.setCurrentInteraction(true);
            }

            asignarTenantDelUsuarioActual();
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ocurrió un error al " +
                    "validar la solicitud.");
        } finally {
            TenantContext.clear();
        }
    }

    /**
     * Se encarga de avisarle a TennatContext cual es el Tenant que esta usando la solicitud actual.
     */
    private static void asignarTenantDelUsuarioActual() {
        if (TenantContext.getListaDeConexiones().get(TenantContext.getCurrentUser()) == null) {
            System.out.print("'Tenant Default (Solicitud)' ");
            TenantContext.setCurrentInteraction(true);
            TenantContext.setCurrentTenant(TenantContext.GENERALDB);
        } else {
            System.out.print("'Tenant Listado (Solicitud)' ");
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
            System.out.println("**********  RECONEXIÓN  **********");
            int firstAt = token.indexOf("@");
            int secondAt = token.indexOf("@", firstAt + 1);

            TenantContext.setCurrentUserByCorreo(token.substring(0, secondAt));
        } else {
            if(url.contains("/token/generar")){
                System.out.print(" INTERACCIÓN AUTOMATICA ");
            } else {
                System.out.print(" INTERACCIÓN DEL USUARIO ");
            }
            TenantContext.setCurrentUser(token);
        }
    }

    /**
     * Método para enviar una respuesta de error en formato JSON.
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{ \"error\": \"" + message + "\" }");
    }

}