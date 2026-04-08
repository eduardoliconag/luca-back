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
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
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
    * ESTE METODO FILTRA TODAS LAS PETICIONES DEL PROYECTO
     * CUALQUIER INTERACCION DEL USUARIO PASA POR AQUÍ
    * */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); //BUSCA LA AUTORIZACION DEL JWT
//
//        if (header == null || header.isBlank()) { //SI EL HEADER NO ES DE AUTORIZACION CONTINUA CON SU EJECUCION
//            chain.doFilter(request, response);
//            return;
//        }

        String reqUri = request.getRequestURI();

        if (endpointsSinToken(reqUri)) {
            chain.doFilter(request, response);
            return;
        }

        String tempToken = SessionService.getCookieValue(request, TOKEN_TEMPORAL);
        String uuid = SessionService.getCookieValue(request, CADENA_UUID);

        String sessionId = SessionService.getCookieValue(request, CADENA_UUID);
        Claims claims = null;
        String correo = null;

        try {
            claims = TokenJwtConfig.parseToken(tempToken); // PARSEA EL TEMP TOKEN PARA TRAER CREDENCIALES
            correo = obtenerCorreoSinUUID(claims);
        } catch (Exception e) {
            SessionService.eliminarCookies(response);
            mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401, false);
            return;
        }


        // SI NO HAY TOKEN TEMPORAL SIGUE EL RECORRIDO
        if (tempToken == null || tempToken.isBlank()) {
            chain.doFilter(request, response);
            return;
        }

        if(!sessionServ.existsTemporal(correo + uuid)){
            sessionServ.logoutPorSesion(correo, sessionId, false);
            sessionServ.eliminarCacheRedis(correo);
            SessionService.eliminarCookies(response);
            mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401, false);
            return;
        }

        // ESTE METODO SE ENCARGA DE HACER LA RECONEXION EN CASO DE NO TENER SU TOKEN BEARER, QUITÉ LA RECONEXION TEMPORALMENTE
        if (endpointsSinBearerYReconexion(request, response, chain, reqUri, header)) return;

        try {
            boolean sesionActiva;
            boolean tempIgualRedis;
            if (!StringUtils.isBlank(tempToken)) { // SI HAY TOKEN TEMPORAL
                try{
                    String ipToken = TokenJwtConfig.getPrivateIpClaim(claims);
                    String ipActual = obtenerIpActual(request);

                    if (ipToken == null || !ipToken.equals(ipActual)) {
                        mensajeDeError(response, 6, MENSAJE_ERROR_IPDISTINTA, 401, false);
                        return;
                    }

                    sesionActiva = sessionServ.isUserLoggedIn(correo + sessionId, false); // DEVUELVE SI HAY UNA LLAVE DE LA SESION (UUID) EN REDIS
                    String tempTokenRedis = sessionServ.getTempToken(correo + sessionId);
                    tempIgualRedis =  tempToken.equals(tempTokenRedis);
                    loggerJWT.severe(tempIgualRedis + ", temp: " + tempToken + " , redis: " + tempTokenRedis);
                    if (sesionActivaEnRedis(request, response, chain, sesionActiva, tempIgualRedis, correo, claims)) return;
                } catch (JwtException e){
                    mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401, false);

                    if (correo != null && sessionId != null) {
                        sessionServ.logoutPorSesion(correo, sessionId, true);
                    } else if (correo != null) {
                        sessionServ.logoutUser(correo);
                    }
                    SessionService.eliminarCookies(response);

                }

            } else {
                mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401, false);

                if (correo != null && sessionId != null) {
                    sessionServ.logoutPorSesion(correo, sessionId, true);
                } else if (correo != null) {
                    sessionServ.logoutUser(correo);
                }
                SessionService.eliminarCookies(response);
            }


        } catch (JwtException e) {
            loggerJWT.severe(KEY_ERROR_JWT + ": " + e.getMessage());
            int rndm = new Random().nextInt(1000);
            if(rndm == 42){
                mensajeDeError(response, 5, "Se supone que esto ya habia quedado, tu no deberías ver esto \uD83D\uDC80.\n" + e.getMessage(), 401, false);
            }
            mensajeDeError(response, 5, "Token inválido o expirado." + e.getMessage(), 401, false);
        }
    }

    private static boolean isUriPublica(String reqUri) {
        return reqUri.contains("/fch-luca/s-validation/forgot-password")
                || reqUri.contains("/fch-luca/s-validation/validation-code");
    }

    private static boolean endpointsSinToken(String uri) {
        return uri.contains("/fch-luca/s-validation/forgot-password")
                || uri.contains("/fch-luca/s-validation/validation-code")
                || uri.contains("/ws")
                || uri.contains("/forgot-password")
                || uri.contains("/validation-code")
                || uri.contains("/inactividad")
                || uri.contains("/sesion-activa")
                || uri.contains("/cerrarSesion")
                || uri.contains("/reconexion")
                || uri.contains("/obtenerNombre")
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/swagger-ui")
                || uri.contains("/swagger");
    }

    /*
    * ESTE METODO FILTRA DE NUEVO LA RUTA OMITIENDO ALGUNAS
    *
    * */
    private boolean endpointsSinBearerYReconexion(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String reqUri, String header) throws IOException, ServletException {
        if ( reqUri.startsWith("/v3/api-docs") || reqUri.startsWith("/swagger-ui") || reqUri.contains("/ws") || reqUri.contains("/swagger")) {
            chain.doFilter(request, response);
            return true;
        }

        if (reqUri.contains("/fch-luca/s-validation/") && !reqUri.contains("/obtenerNombre") // HASTA ESTE PUNTO NO HAY UN TOKEN BEARER
                || reqUri.contains("/inactividad")|| reqUri.contains("/sesion-activa")) { // Si la solicitud es de recuperación y paso los filtros.
            sinBearer(request, response, chain); // CONTROLA LA RECUPERACION DE CONTRASEÑA
            return true;
        }
//        if (reqUri.contains("reconexion")) { //SI EL REQUEST VINO DE UNA RECONEXION TRATA DE RECONECTAR T0D0
//            reconexionMain(request, response, chain, header);
//            return true;
//        }
        return false;
    }

    private boolean sesionActivaEnRedis(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
                                        boolean sesionActiva, boolean tempIgualRedis, String correo, Claims claims) throws IOException, ServletException {
        if (sesionActiva && tempIgualRedis) {

            String uuid = SessionService.getCookieValue(request, CADENA_UUID);

            if (uuid != null && !uuid.isBlank()) {
                String ip = TokenJwtConfig.getPrivateIpClaim(claims);
                String ipActual = obtenerIpActual(request);

                if (ip == null || !ip.equals(ipActual)) {
                    mensajeDeError(response, 6, MENSAJE_ERROR_IPDISTINTA, 401, false);
                    return true;
                }

                if (sessionServ.debeRenovarTemporal(correo, uuid)) {
                    String nuevoToken = sessionServ.renovarTokenTemporal(correo, uuid, ipActual);
                    SessionService.setCookie(response, TOKEN_TEMPORAL, nuevoToken, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
                    sessionServ.renovarPermisos(correo);
                    sessionServ.renovarZonaHoraria(correo);
                    sessionServ.renovarCacheRedisUsuario(correo, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
                }

                SessionService.setCookie(response, CADENA_UUID, uuid, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);

            }

           renovarCookiesSiPresentes(request, response);
            autenticarUsuario(correo);
            TenantContext.setCurrentUserByCorreo(correo);
            chain.doFilter(request, response);
            return true;
        }
        return false;
    }

    /**
     * Reenvía las cookies MAIN, FUSION, UUID y TEMP_TOKEN con el mismo valor y TTL, para que el navegador
     * renueve su fecha de expiración (sliding). Así, mientras el usuario haga requests, las cookies no mueren
     * y no se depende de un contador en el front para llamar reconexión.
     */
    private void renovarCookiesSiPresentes(HttpServletRequest request, HttpServletResponse response) {
//        String uuid = SessionService.getCookieValue(request, CADENA_UUID);
//        String temp = SessionService.getCookieValue(request, TOKEN_TEMPORAL);
//        if (uuid != null && !uuid.isBlank()) {
//            SessionService.setCookie(response, CADENA_UUID, uuid, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
//        }
//        if (temp != null && !temp.isBlank()) {
//            SessionService.setCookie(response, TOKEN_TEMPORAL, temp, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
//        }
    }

    // DEVUELVE EL CORREO DE CREDENCIALES EN CLAIMS
    public static String obtenerCorreoSinUUID(Claims claims) {
        String correo = TenantContext.getCurrentUser();
        if(correo == null) {
            correo = claims.getSubject();
            if(correo.contains(":") && correo.split(":").length >= 2){
                correo = correo.split(":")[0];
            }
        }
        return correo;
    }

    /**
     * Funcionará solo si el token de autenticacion es main y no un temporal, nos permite recuperar nuevos token main y
     *  temporal después de validar varios datos.
     */
    private void reconexionMain(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String header) throws IOException, ServletException {
        if (request == null) {
            mensajeDeError(response, 1, MENSAJE_ERROR_TOKENAUTENTICACION, 401, false);
            return;
        }
        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, "").trim(); // TRAE EL TOKEN BEARER

        if(token.isEmpty()){ //SI NO HAY BEARER
            mensajeDeError(response, 1, MENSAJE_ERROR_TOKENAUTENTICACION, 401, false);
            return;
        }

        int firstAt = token.indexOf("@"); // Ubicación del primer @ en el token recibido.
        int secondAt = token.indexOf("@", firstAt + 1); // Ubicación del segundo @ en el token recibido.


        if (firstAt == -1 || secondAt == -1) { // Si el token recibido no tiene 2 @.
            mensajeDeError(response, 2, MENSAJE_ERROR_TOKENAUTENTICACION, 401, false);
            return;
        }

        String usuario = token.substring(0, secondAt); // Recortamos el token recibido para extraer el usuario usando la ubicación del segundo @.
        String sessionId = SessionService.getCookieValue(request, CADENA_UUID); //DEVUELVE EL UUID DE LA SESSION
        String cookieTemp = SessionService.getCookieValue(request, TOKEN_TEMPORAL);

        // VALIDA SI HAY TOKEN MAIN CON TIEMPO              Y   SI TIENE UN TOKEN TEMPORAL SIN TIEMPO
//        if (!esValidoTokenTemporalV2(usuario + sessionId)) { // Si el usuario tiene un Token Temporal activo en Redis.
            sessionServ.deleteKey(usuario, false); // BORRA EL TOKEN TEMPORAL
            String tokenTemporalRedis = sessionServ.getTempToken(usuario + sessionId); // GENERA UN NUEVO TOKEN TEMPORAL
            if (tokenTemporalRedis != null) { // SI SE GENERA ESE TOKEN TEMPORAL
                SessionService.setCookie(response, TOKEN_TEMPORAL, tokenTemporalRedis, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION); // SETEA EL NUEVO TOKEN COMO COOKIE
            }
            mensajeDeError(response, 3, tokenTemporalRedis, 200, true);
            return;
//        }
//        mensajeDeError(response, 4, MENSAJE_ERROR_TOKENAUTENTICACION, 401, false);
    }

    /**
     * Verifica si hay un token temporal activo para el usuario recibido.
     * @param correo Dirección de correo del solicitante.
     */
    private boolean esValidoTokenTemporal(String correo){
        return sessionServ.isUserLoggedIn(correo, false);
    }
    private boolean esValidoTokenTemporalV2(String correo){
        return sessionServ.getSessionTTL(correo, false) != 2;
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
     * @param error Cadena de texto que contiene un error específico.
     */
    public static void mensajeDeError(HttpServletResponse response, int error, String mensaje, int clvError, boolean tokenVivo) throws IOException {
        Map<String, Object> body = new HashMap<>();
        body.put(KEY_ERROR_JWT, error);
        if(tokenVivo){
            body.put(KEY_TOKENTEMPORAL, mensaje);
        }else {
            body.put(KEY_MENSAJE, mensaje);
        }
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(clvError);
        response.setContentType("application/json");
    }

    /**
     * Funcionará solo si el token de autenticación es de Recuperación o esta vació péro cumple con las validaciones,
     *  nos permite hacer el proceso de recuperación de una cuenta cambiando la contraseña del solicitante sin
     *  forzarlo a que tenga el tokenTemporal, tokenMain y tokenFusion.
     */
    private void sinBearer(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        String endP = request.getRequestURI();
        if((endP.contains("/forgot-password") || endP.contains("/validation-code")) // CONTINUA SI ESTÁ RECUPERANDO CONTRASEÑA, ENVIANDO EL CODIGO DE RECUPERACION,
                || endP.contains("/inactividad") || endP.contains("/sesion-activa")){ // HAY INACTIVIDAD O SE LLAMA A SESION ACTIVA
            chain.doFilter(request, response);
            return;
        } else if(endP.contains("/reset-password")){ // PARA RESETAR LA CONTRASEÑA
            try {
                String token = SessionService.getCookieValue(request, TOKEN_RECUPERACION); // TRAE EL TOKEN DE RECUPERACION
                Claims claims = TokenJwtConfig.parseToken(token); // OBTIENE CLAIMS CON LAS CREDENCIALES
                String correo = claims.getSubject(); // OBTIENE EL CORREO QUE SE ESTÁ RECUPERANDO

                if(sessionServ.isRecuperacionLoggedIn(correo) && sessionServ.getRecuperacionToken(correo).equals(token)){ // SI TIENE CORREO DE RECUPERACION EL REDIS Y VERIFICA SI ES EL MISMO TOKEN DE REDIS QUE EL DEL NAVEGADOR
                    chain.doFilter(request, response);
                    return;
                }
                mensajeDeError(response, 4, "No existe un codigo de validación activo.", 401, false);
            } catch(JwtException e) {
                loggerJWT.log(Level.SEVERE, e.getMessage(), e);
                mensajeDeError(response, 2, "El token recibido para el cambio de contraseña es invalido.", 401, false);
            }
            return;
        }
        mensajeDeError(response, 5, "No cumple con los requisitos para la recuperación.", 401, false);
    }

    private void autenticarUsuario(String correo) {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(correo, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private static String obtenerIpPrivada(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }


}
