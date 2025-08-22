package mx.com.ficachi.fch_luca_back.master.login.auth.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.configuration.SessionNotifier;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

/**
 * Clase encargada de validar las credenciales que se reciben cuando un usuario hace login.
 */
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter{

    private final SessionService sessionServ;
    @Autowired
    private SessionNotifier sessionNotifier;

    @Autowired
    private UsuarioService userService;

    Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        this.sessionServ = sessionServ;
        setAuthenticationManager(authenticationManager);
    }

    public static Map<String, Integer> mapaDeSesiones = new HashMap<>();
    /**
     * Recibe la solicitud para luego extraer los datos y crear un objeto de tipo Usuario y finalizar autenticando
     *  estos datos.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {

        Usuario user;
        String correo = null;
        String password = null;

        try {
            user = new ObjectMapper().readValue(request.getInputStream(), Usuario.class);
            correo = user.getCorreo();
            password = user.getPassword();

        } catch (IOException e) {
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ERROR, e);
            logger.log(Level.SEVERE, e.getMessage(), e);
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(correo, password);
        return getAuthenticationManager().authenticate(authToken);
    }

    /**
     * Se usa cuando el token se creo correctamente, y valida con los tokens de redis si la cuenta esta activa para
     *  aplicar duplicidad.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
            Authentication authResult) throws IOException {

        String tokenTemp;
        String tokenMn;
        String correo = ((User) authResult.getPrincipal()).getUsername();
        if (!sessionServ.isFusionLoggedIn(correo)) {
            mapaDeSesiones.remove(correo);
        }
        List<String> sesiones = sessionServ.getSessionsSet(correo);
        int n = sesiones == null ? 0 : sesiones.size();
        String requestUserAgent = request.getHeader(CADENA_USERAGENT); // Obtenemos la cabecera que guarda el tipo de dispositivo con el que se inició sesión.
        String ip = request.getHeader("X-Forwarded-For"); // Si usas proxy, nginx, etc.
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } // IP directa si no hay proxy
        String newSessionId = ":" + UUID.randomUUID();
        Map<String, Object> permisos = userService.obtenerPermisosByCorreo(correo);

        tokenTemp = TokenJwtConfig.generateTemporalToken(correo);
        tokenMn = TokenJwtConfig.generateMainToken(correo);

        sessionServ.registerSession(correo + newSessionId, tokenTemp, tokenMn);
        sessionServ.registerPermisos(correo, permisos);
        n++;
        if (n > 2) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of(KEY_ERROR, CODIGO_EXISTENTE, KEY_MENSAJE, MENSAJE_ERROR_LIMITE_SESIONES)));
            return;
        }

        if(sesiones == null) sesiones = new ArrayList<>();
        sesiones.add(newSessionId);
        sessionServ.registerSessionsSet(correo, sesiones);

        if(sesiones.size() > 1){
            Map<String,Object> infoB = Map.of("ip", ip, "ua", requestUserAgent);
            String sessionA = sessionServ.getPrimarySession(correo);
            if(sessionA != null) {
                sessionNotifier.notificarOtraSesion(correo, newSessionId, infoB);
                sessionServ.registerSessionsSet(correo, List.of(sessionA , newSessionId));
            }

        }else{
            sessionServ.registerPrimarySession(correo, newSessionId);
        }

        Map<String, Object> body = new HashMap<>();
        String fusionToken = sessionServ.registerSessionFusion(tokenMn, tokenTemp, requestUserAgent, correo, ip, null, newSessionId);
        sessionServ.eliminarTknRecp(correo);
        SessionService.eliminarCookiesRecuperacion(response);
        sessionServ.actualizarUltimaConexion(correo);
        SessionService.setCookie(response, TOKEN_MAIN, tokenMn, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_FUSION, fusionToken, 3600); // 61 mins
        SessionService.setCookie(response, CADENA_UUID, newSessionId, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);

        if(sessionServ.getFusionToken(correo + newSessionId).equals(SessionService.getCookieValue(request,TOKEN_FUSION))) {
            logger.log(Level.INFO, "Fusion Token: Coincide con Redis, sesion iniciada.");
        }
        body.put(TOKEN_TEMPORAL, tokenTemp);
        body.put(CADENA_CORREO, correo);
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(200);
        response.setContentType(TIPODECONTENIDO_JSON);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, // Metodo de Autenticacion Fallida
            AuthenticationException failed) throws IOException {

        Map<String, Object> body = new HashMap<>();
        body.put(KEY_MENSAJE, MENSAJE_ERROR_AUTENTICACION);
        body.put(KEY_ERROR, failed.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(401);
        response.setContentType(TIPODECONTENIDO_JSON);
    }
    
}