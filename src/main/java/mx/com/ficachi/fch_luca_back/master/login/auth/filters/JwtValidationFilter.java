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
    /**
     * Metodo utilizado internamente por spring
     * con el cual se valida que el token de
     * autenticacion sea correcto.
     */
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain chain) throws IOException, ServletException {
//        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Cabecera que contiene el Token Bearer.
//        String reqUri = request.getRequestURI(); // Dirección del EndPoint al que se dirige la solicitud.
//
//        if (reqUri.startsWith("/v3/api-docs") || reqUri.startsWith("/swagger-ui") || reqUri.contains("/swagger")) {
//            chain.doFilter(request, response);
//            return;
//        }
//
//        if (reqUri.contains("/fch-luca/s-validation/") && !reqUri.contains("/obtenerNombre")) { // Si la solicitud es de recuperación y paso los filtros.
//            sinBearer(request, response, chain, header);
//            return;
//        }
//
//        if(header == null || !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)){ // Si el token es invalido.
//            mensajeDeError(response, 1, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
//            return;
//        }
//
//        if (reqUri.contains("reconexion")) { // Si la solicitud es una reconexión y paso los filtros.
//            reconexionMain(request, response, chain, header);
//            return;
//        }
//
//        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Token recortado proveniente del Token Bearer recibido.
//
//        try {
//            Claims claims = TokenJwtConfig.parseToken(token);
//
//            String username = claims.getSubject(); // Correo de quien manda la solicitud.
//
//            if (!esValidoTokenTemporal(username)) { // Si el usuario no tiene un Token Temporal registrado en Redis.
//                mensajeDeError(response, 2,"Token Temporal Caducado, inicie sesion nuevamente.", 401);
//                return;
//            }
//
//            if (!token.equals(sessionServ.getTempToken(username))) { // Si el token del usuario que se tiene en Redis no es el mismo que el que se recibio.
//                mensajeDeError(response, 2, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
//                return;
//            }
//
//            UsernamePasswordAuthenticationToken authtentication = new UsernamePasswordAuthenticationToken(username, null,
//                    Collections.emptyList()); // Indicamos que las solicitudes de este usuario son validas.
//            SecurityContextHolder.getContext().setAuthentication(authtentication);
//
//            chain.doFilter(request, response);
//        } catch(JwtException e) {
//            loggerJWT.log(Level.SEVERE, e.getMessage(), e);
//            mensajeDeError(response, 5, e.getMessage(), 401);
//        }
//    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Cabecera que contiene el Token Bearer.
        String reqUri = request.getRequestURI(); // Dirección del EndPoint al que se dirige la solicitud.

        if (reqUri.startsWith("/v3/api-docs") || reqUri.startsWith("/swagger-ui") || reqUri.contains("/swagger")) {
            chain.doFilter(request, response);
            return;
        }

        if (reqUri.contains("/fch-luca/s-validation/") && !reqUri.contains("/obtenerNombre")) { // Si la solicitud es de recuperación y paso los filtros.
            sinBearer(request, response, chain, header);
            return;
        }

        String tempToken = SessionService.getCookieValue(request, "TEMP_TOKEN");
        String fusionToken = SessionService.getCookieValue(request, "FUSION_TOKEN");


        try {
            if (fusionToken == null || fusionToken.isEmpty()) {
                throw new JwtException(MENSAJE_ERROR_VALIDARTOKENS);
            }

            String[] partes = fusionToken.split("\\|");
            if (partes.length != 4) {
                throw new JwtException(MENSAJE_ERROR_VALIDARTOKENS);
            }

            String ip = partes[3];
            String ipActual = request.getHeader("X-Forwarded-For");
            if (ipActual == null || ipActual.isBlank()) {
                ipActual = request.getRemoteAddr();
            } else if (ipActual.contains(",")) {
                ipActual = ipActual.split(",")[0].trim(); // por si vienen múltiples IPs
            }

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
                if (respuesta.containsKey(KEY_TOKENPRINCIPAL) && respuesta.containsKey(KEY_TOKENTEMPORAL)) {
                    String nuevoMn = respuesta.get(KEY_TOKENPRINCIPAL).toString();
                    String nuevoTmp = respuesta.get(KEY_TOKENTEMPORAL).toString();
                    String nuevoFusion = nuevoMn + "|" + userAgent + "|" + nuevoTmp + "|" + ipActual;

                    SessionService.setCookie(response, "MAIN_TOKEN", nuevoMn, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
                    SessionService.setCookie(response, "TEMP_TOKEN", nuevoTmp, (int) TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
                    SessionService.setCookie(response, "FUSION_TOKEN", nuevoFusion, 3600);
                    autenticarUsuario(correo);
                    TenantContext.setCurrentUserByCorreo(correo);
                    chain.doFilter(request, response);
                } else {
                    throw new JwtException(MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
                }
                return;
            }

        mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401);
    } catch (JwtException e) {
        loggerJWT.severe(KEY_ERROR_JWT + ": " + e.getMessage());
        mensajeDeError(response, 5, "Token inválido o expirado.", 401);
    }
}

    /**
     * Verifica si hay un token temporal activo para el usuario recibido.
     * @param correo Dirección de correo del solicitante.
     */
    private boolean esValidoTokenTemporal(String correo){
        return sessionServ.isUserLoggedIn(correo, false);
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
     * Funcionara solo si el token de autenticacion es main y no un temporal, nos permite recuperar nuevos token main y
     *  temporal despues de validar varios datos.
     */
    private void reconexionMain(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String header) throws IOException, ServletException {
        if (header == null || !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)) { // Si la cabecera recibida no es valida.
            mensajeDeError(response, 1, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
            return;
        }
        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, "").trim(); // Token recortado proveniente del Token Bearer recibido.

        if(token.isEmpty()){
            mensajeDeError(response, 1, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
            return;
        }

        int firstAt = token.indexOf("@"); // Ubicación del primer @ en el token recibido.
        int secondAt = token.indexOf("@", firstAt + 1); // Ubicación del segundo @ en el token recibido.


        if (firstAt == -1 || secondAt == -1) { // Si el token recibido no tiene 2 @.
            mensajeDeError(response, 2, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
            return;
        }
        String usuario = token.substring(0, secondAt); // Recortamos el token recibido para extraer el usuario usando la ubicación del segundo @.
        String tokenValido = token.substring(secondAt + 1); // Recortamos el token recibido para extraer el tTken Main usando la unicación del segundo @.

        if (esValidoTokenTemporal(usuario)) { // Si el usuario tiene un Token Temporal activo en Redis.
            mensajeDeError(response, 3, MENSAJE_ERROR_TOKENEXISTENTE, 200);
            return;
        }

        String fusionTokenStored = sessionServ.getFusionToken(usuario); // Obtención del Token Fusiin proveniente de Redis.

        if (fusionTokenStored != null && tokenValido.equals(fusionTokenStored.substring(0, fusionTokenStored.indexOf("@")))) { // Si existe el Token Fusion en Redis y la parte del mismo que tiene el ultimo Token Main registrado coincide con el recibido por medio de la solicitud.

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(tokenValido, null, Collections.emptyList()); // Indicamos que las solicitudes de este usuario son validas.

            SecurityContextHolder.getContext().setAuthentication(authToken);
            chain.doFilter(request, response);
            return;
        }

        mensajeDeError(response, 4, MENSAJE_ERROR_TOKENAUTENTICACION, 401);
    }

    /**
     * Funcionara solo si el token de autenticacion es de Recuperación o esta vació pero cumple con las validaciones,
     *  nos permite hacer el proceso de recuperación de una cuenta cambiando la contraseña del solicitante sin
     *  forzarlo a que tenga el tokenTemporal, tokenMain y tokenFusion.
     */
    private void sinBearer(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String header) throws IOException, ServletException {
        String endP = request.getRequestURI();

        if((endP.contains("/forgot-password") || endP.contains("/validation-code"))){ // Son los unicos endPoints que no necesitan TokenBearer.
            chain.doFilter(request, response);
            return;
        } else if(endP.contains("/reset-password")){ // Es el unico endPoint que necesita tokenBearer.
            try {
                String token = SessionService.getCookieValue(request, "RECUPERACION_TOKEN");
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