package mx.com.ficachi.fch_luca_back.master.login.auth.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class JwtValidationFilter extends BasicAuthenticationFilter {

    private final SessionService sessionServ;

    Logger loggerJWT = Logger.getLogger(JwtValidationFilter.class.getName());

    public JwtValidationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        super(authenticationManager);
        this.sessionServ = sessionServ;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        String reqUri = request.getRequestURI(); // Dirección del EndPoint al que se dirige la solicitud.

        if (reqUri.startsWith("/v3/api-docs") || reqUri.startsWith("/swagger-ui") || reqUri.contains("/swagger")) {
            chain.doFilter(request, response);
            return;
        }

        if (reqUri.contains("/fch-luca/s-validation/") && !reqUri.contains("/obtenerNombre")) { // Si la solicitud es de recuperación y paso los filtros.
            sinBearer(request, response, chain);
            return;
        }

        String tempToken = SessionService.getCookieValue(request, TOKEN_TEMPORAL);
        String fusionToken = SessionService.getCookieValue(request, TOKEN_FUSION);


        try {
            if (fusionToken == null || fusionToken.isEmpty()) {
                throw new JwtException(MENSAJE_ERROR_VALIDARTOKENS);
            }

            String[] partes = fusionToken.split("\\|");
            if (partes.length != 4) {
                throw new JwtException(MENSAJE_ERROR_VALIDARTOKENS);
            }

            String ip = partes[3];
            String ipActual = obtenerIpActual(request);

            if(!ip.equals(ipActual)) {
                throw new JwtException(MENSAJE_ERROR_IPDISTINTA);
            }

            if (tempToken != null && !tempToken.isEmpty()) {
                Claims claims = TokenJwtConfig.parseToken(tempToken);
                String correo = claims.getSubject();

                if (sessionServ.isUserLoggedIn(correo, false) &&
                        tempToken.equals(sessionServ.getTempToken(correo))) {
                    autenticarUsuario(correo);
                    TenantContext.setCurrentUserByCorreo(correo);
                    chain.doFilter(request, response);
                    return;
                }
            }else {

                String tokenMain = partes[0];
                String userAgent = partes[1];
                String tokenTemp = partes[2];
                Claims claims = TokenJwtConfig.parseToken(tokenMain);
                String correo = claims.getSubject();

                Map<String, Object> respuesta = sessionServ.comprobarFusion(correo, tokenMain, tokenTemp, userAgent, ip);
                if (!respuesta.containsKey(KEY_TOKENPRINCIPAL) && !respuesta.containsKey(KEY_TOKENTEMPORAL)) {
                    throw new JwtException(MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
                }

                String nuevoMn = respuesta.get(KEY_TOKENPRINCIPAL).toString();
                String nuevoTmp = respuesta.get(KEY_TOKENTEMPORAL).toString();
                String nuevoFusion = nuevoMn + "|" + userAgent + "|" + nuevoTmp + "|" + ipActual;

                SessionService.setCookie(request, response, TOKEN_MAIN, nuevoMn, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
                SessionService.setCookie(request, response, TOKEN_TEMPORAL, nuevoTmp, (int) TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
                SessionService.setCookie(request, response, TOKEN_FUSION, nuevoFusion, 3600);
                autenticarUsuario(correo);
                TenantContext.setCurrentUserByCorreo(correo);
                chain.doFilter(request, response);
                return;
            }

        mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401);
    } catch (JwtException e) {
        loggerJWT.severe(KEY_ERROR_JWT + ": " + e.getMessage());
        mensajeDeError(response, 5, "Token inválido o expirado.", 401);
    }
    }

    private static String obtenerIpActual(HttpServletRequest request) {
        String ipActual = request.getHeader("X-Forwarded-For");
        if (ipActual == null || ipActual.isBlank()) {
            ipActual = request.getRemoteAddr();
        } else if (ipActual.contains(",")) {
            ipActual = ipActual.split(",")[0].trim(); // por si vienen múltiples IPs
        }
        return ipActual;
    }

    /**
     * Se encarga de facilitarle a todos los métodos un mensaje de error con código de no autorizado.
     * @param response Respues a regresar.
     * @param error Cadena de texto que contiene un error especifico.
     */
    private static void mensajeDeError(HttpServletResponse response, int error, String mensaje, int clvError) throws IOException {
        Map<String, Object> body = new HashMap<>();
        body.put(KEY_ERROR_JWT, error);
        body.put(KEY_MENSAJE, mensaje);
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(clvError);
        response.setContentType("application/json");
    }

    /**
     * Funcionara solo si el token de autenticacion es de Recuperación o esta vació pero cumple con las validaciones,
     *  nos permite hacer el proceso de recuperación de una cuenta cambiando la contraseña del solicitante sin
     *  forzarlo a que tenga el tokenTemporal, tokenMain y tokenFusion.
     */
    private void sinBearer(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        String endP = request.getRequestURI();

        if((endP.contains("/forgot-password") || endP.contains("/validation-code"))){ // Son los unicos endPoints que no necesitan TokenBearer.
            chain.doFilter(request, response);
            return;
        } else if(endP.contains("/reset-password")){ // Es el unico endPoint que necesita tokenBearer.
            try {
                String token = SessionService.getCookieValue(request, TOKEN_RECUPERACION);
                Claims claims = TokenJwtConfig.parseToken(token);
                String correo = claims.getSubject();

                if(sessionServ.isRecuperacionLoggedIn(correo) && sessionServ.getRecuperacionToken(correo).equals(token)){ // Verificar que el tokenRecuperacion este habilitado.
                    chain.doFilter(request, response);
                    return;
                }
                mensajeDeError(response, 4, "No existe un codigo de validación activo.", 401);
            } catch(JwtException e) {
                loggerJWT.log(Level.SEVERE, e.getMessage(), e);
                mensajeDeError(response, 2, "El token recibido para el cambio de contraseña es invalido.", 401);
            }
            return;
        }
        mensajeDeError(response, 5, "No cumple con los requisitos para la recuperación.", 401);
    }

    private void autenticarUsuario(String correo) {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(correo, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }


}