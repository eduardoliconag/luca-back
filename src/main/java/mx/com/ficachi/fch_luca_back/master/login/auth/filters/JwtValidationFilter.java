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
import java.util.Random;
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
//        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); //BUSCA LA AUTORIZACION DEL JWT
//
//        if (header == null || header.isBlank()) { //SI EL HEADER NO ES DE AUTORIZACION CONTINUA CON SU EJECUCION
//            chain.doFilter(request, response);
//            return;
//        }


        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); //BUSCA LA AUTORIZACION DEL JWT
        String tempToken = null;

        // TRATA DE BUSCAR EL TOKEN TEMPORAL EN REDIS, SI NO LO ENCUENTRA LO CREA
        if (header != null && !header.isBlank() && header.startsWith(TokenJwtConfig.PREFIX_TOKEN)) {
            tempToken = header.replace(TokenJwtConfig.PREFIX_TOKEN, "").trim();
        } else {
            tempToken = SessionService.getCookieValue(request, TOKEN_TEMPORAL);
        }

        // SI NO HAY TOKEN TEMPORAL SIGUE EL RECORRIDO
        if (tempToken == null || tempToken.isBlank()) {
            chain.doFilter(request, response);
            return;
        }

        String reqUri = request.getRequestURI(); //OBTIENE LA RUTA DE LA PETICION

        // ESTE METODO SE ENCARGA DE HACER LA RECONEXION EN CASO DE NO TENER SU TOKEN BEARER
        if (endpointsSinBearerYReconexion(request, response, chain, reqUri, header)) return;

//        String tempToken = header.replace(TokenJwtConfig.PREFIX_TOKEN, "");
        String sessionId = SessionService.getCookieValue(request, CADENA_UUID);
        String fusionToken = SessionService.getCookieValue(request, TOKEN_FUSION);

        try {
            if (fusionToken == null || fusionToken.isEmpty()) {
                throw new JwtException(MENSAJE_ERROR_VALIDARTOKENS_FUSION);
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
            boolean sesionActiva;
            boolean tempIgualRedis;
            if (!tempToken.isEmpty()) {
                Claims claims = TokenJwtConfig.parseToken(tempToken);
                String correo = obtenerCorreoSinUUID(claims);

                sesionActiva = sessionServ.isUserLoggedIn(correo + sessionId, false);
                String tempTokenRedis = sessionServ.getTempToken(correo + sessionId);
                tempIgualRedis =  tempToken.equals(tempTokenRedis);
                if (sesionActivaEnRedis(request, response, chain, sesionActiva, tempIgualRedis, correo)) return;
            }else {
                regenerarTokenMainYFusion(request, response, chain, partes, sessionId, ip, ipActual);
                return;
            }
            if(!sesionActiva){
                mensajeDeError(response, 1, "Sesión inactiva, el token ya expiró en redis.", 401, false);
            }
            if(!tempIgualRedis){
                mensajeDeError(response, 1, "El token enviado no coincide con el de Redis", 401, false);
            }
            mensajeDeError(response, 1, "Sesión expirada. Reautenticarse.", 401, false);
        } catch (JwtException e) {
            loggerJWT.severe(KEY_ERROR_JWT + ": " + e.getMessage());
            int rndm = new Random().nextInt(1000);
            if(rndm == 42){
                mensajeDeError(response, 5, "Se supone que esto ya habia quedado, tu no deberías ver esto \uD83D\uDC80.\n" + e.getMessage(), 401, false);
            }
            mensajeDeError(response, 5, "Token inválido o expirado." + e.getMessage(), 401, false);
        }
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
        if (reqUri.contains("reconexion")) { //SI EL REQUEST VINO DE UNA RECONEXION TRATA DE RECONECTAR T0D0
            reconexionMain(request, response, chain, header);
            return true;
        }
        return false;
    }

    private boolean sesionActivaEnRedis(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
                                        boolean sesionActiva, boolean tempIgualRedis, String correo) throws IOException, ServletException {
        if (sesionActiva && tempIgualRedis) {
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
        String main = SessionService.getCookieValue(request, TOKEN_MAIN);
        String fusion = SessionService.getCookieValue(request, TOKEN_FUSION);
        String uuid = SessionService.getCookieValue(request, CADENA_UUID);
        String temp = SessionService.getCookieValue(request, TOKEN_TEMPORAL);
        if (main != null && !main.isBlank()) {
            SessionService.setCookie(response, TOKEN_MAIN, main, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        }
        if (fusion != null && !fusion.isBlank()) {
            SessionService.setCookie(response, TOKEN_FUSION, fusion, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        }
        if (uuid != null && !uuid.isBlank()) {
            SessionService.setCookie(response, CADENA_UUID, uuid, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        }
        if (temp != null && !temp.isBlank()) {
            SessionService.setCookie(response, TOKEN_TEMPORAL, temp, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
        }
    }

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

    private void regenerarTokenMainYFusion(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String[] partes, String sessionId, String ip, String ipActual) throws IOException, ServletException {
        String tokenMain = partes[0];
        String userAgent = partes[1];
        String tokenTemp = partes[2];

        Claims claims = TokenJwtConfig.parseToken(tokenMain);
        String correo = claims.getSubject();

        Map<String, Object> respuesta = sessionServ.comprobarFusion(correo + sessionId, tokenMain, tokenTemp, userAgent,  ip, false, response);
        if (!respuesta.containsKey(KEY_TOKENPRINCIPAL) && !respuesta.containsKey(KEY_TOKENTEMPORAL)) {
            throw new JwtException(MENSAJE_ERROR_VALIDARROKENS_RECONEXION);
        }

        String nuevoMn = respuesta.get(KEY_TOKENPRINCIPAL).toString();
        String nuevoTmp = respuesta.get(KEY_TOKENTEMPORAL).toString();
        String nuevoFusion = nuevoMn + "|" + userAgent + "|" + nuevoTmp + "|" + ipActual;

        SessionService.setCookie(response, TOKEN_MAIN, nuevoMn, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_FUSION, nuevoFusion, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_TEMPORAL, nuevoTmp, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
        autenticarUsuario(correo);
        TenantContext.setCurrentUserByCorreo(correo);
        chain.doFilter(request, response);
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
        String tokenMainCookie = SessionService.getCookieValue(request, TOKEN_MAIN); //DEVUELVE EL TOKEN MAIN
        String sessionId = SessionService.getCookieValue(request, CADENA_UUID); //DEVUELVE EL UUID DE LA SESSION

        // VALIDA SI HAY TOKEN MAIN CON TIEMPO              Y   SI TIENE UN TOKEN TEMPORAL SIN TIEMPO
        if (esValidoTokenMainV2(usuario + sessionId) && !esValidoTokenTemporalV2(usuario + sessionId)) { // Si el usuario tiene un Token Temporal activo en Redis.
            sessionServ.deleteKey(usuario, false); // BORRA EL TOKEN TEMPORAL
            String tokenTemporalRedis = sessionServ.getTempToken(usuario + sessionId); // GENERA UN NUEVO TOKEN TEMPORAL
            if (tokenTemporalRedis != null) { // SI SE GENERA ESE TOKEN TEMPORAL
                SessionService.setCookie(response, TOKEN_TEMPORAL, tokenTemporalRedis, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION); // SETEA EL NUEVO TOKEN COMO COOKIE
            }
            mensajeDeError(response, 3, tokenTemporalRedis != null ? tokenTemporalRedis : tokenMainCookie, 200, true);
            return;
        }

        String fusionTokenStored = sessionServ.getFusionToken(usuario+sessionId); // OBTIENE EL TOKEN FUSION
        if (fusionTokenStored != null && tokenMainCookie != null && tokenMainCookie.equals(fusionTokenStored.substring(0, fusionTokenStored.indexOf("|")))) { // Si existe el Token Fusion en Redis y la parte del mismo que tiene el ultimo Token Main registrado coincide con el recibido por medio de la solicitud.

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(tokenMainCookie, null, Collections.emptyList()); // Indicamos que las solicitudes de este usuario son validas.

            SecurityContextHolder.getContext().setAuthentication(authToken);
            chain.doFilter(request, response);
            return;
        }

        mensajeDeError(response, 4, MENSAJE_ERROR_TOKENAUTENTICACION, 401, false);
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
    private boolean esValidoTokenMainV2(String correo){
        return sessionServ.getSessionTTL(correo, true) != 2;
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
    private static void mensajeDeError(HttpServletResponse response, int error, String mensaje, int clvError, boolean tokenVivo) throws IOException {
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


}