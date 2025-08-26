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

    Logger log = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        this.sessionServ = sessionServ;
        setAuthenticationManager(authenticationManager);
    }

    public static final Map<String, Integer> mapaDeSesiones = new HashMap<>();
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
            log.log(Level.SEVERE, e.getMessage(), e);
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(correo, password);
        return getAuthenticationManager().authenticate(authToken);
    }

    /**
     * Se usa cuando el token se creó correctamente, y valída con los tokens de redis si la cuenta está activa para
     *  aplicar duplicidad.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authResult) throws IOException {
        String correo = ((User) authResult.getPrincipal()).getUsername();
        String ua = request.getHeader(CADENA_USERAGENT);
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();

        // 1) Calcula cuántas sesiones hay *antes* de registrar tokens
        List<Object> sesiones = sessionServ.getSessions(correo);       // LRANGE 0 -1
        int current = (sesiones != null) ? sesiones.size() : 0;
        if (current >= 2) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(TIPODECONTENIDO_JSON);
            response.getWriter().write(new ObjectMapper()
                    .writeValueAsString(Map.of(KEY_ERROR, CODIGO_EXISTENTE, KEY_MENSAJE, MENSAJE_ERROR_LIMITE_SESIONES)));
            return;
        }

        // 2) Genera nuevos IDs/tokens
        String uuid = ":" + UUID.randomUUID();
        String tokenTemp = TokenJwtConfig.generateTemporalToken(correo);
        String tokenMn   = TokenJwtConfig.generateMainToken(correo);

        // 3) Registra tokens y permisos (ya sabemos que no excedemos el límite)
        sessionServ.registerSession(correo + uuid, tokenTemp, tokenMn);
        Map<String, Object> permisos = userService.obtenerPermisosByCorreo(correo);
        sessionServ.registerPermisos(correo, permisos);

        // 4) Agrega la sesión a la lista
        sessionServ.addSession(correo, uuid); // RPUSH (primera queda en índice 0)

        // 5) Si ya existía otra sesión, notifica "segunda sesión detectada" a la previa
        if (current == 1) {
            // La principal es índice 0 (la primera que entró)
            String sessionA = sessionServ.getPrimarySessionFromList(correo); // LINDEX 0
            if (sessionA != null) {
                Map<String, Object> infoB = Map.of("ip", ip, "ua", ua);
                // Notifica a la otra sesión; este metodo debe enviar a "correo|sessionA", no a todos
                sessionNotifier.notificarOtraSesion(correo, uuid, infoB);
            }
        }
        // Si current == 0, esta es la primera sesión; ya es principal por RPUSH (índice 0).
        // No llames promoteAsPrimary aquí.

        // 6) Fusion + housekeeping
        String fusion = sessionServ.registerSessionFusion(tokenMn, tokenTemp, ua, correo + uuid, ip, null);
        sessionServ.eliminarTknRecp(correo);
        SessionService.eliminarCookiesRecuperacion(response);
        sessionServ.actualizarUltimaConexion(correo);

        // 7) Setea cookies
        SessionService.setCookie(response, TOKEN_MAIN,   tokenMn, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_FUSION, fusion,  3600);
        SessionService.setCookie(response, CADENA_UUID,  uuid,    (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);

        if (sessionServ.getFusionToken(correo + uuid)
                .equals(SessionService.getCookieValue(request, TOKEN_FUSION))) {
            log.log(Level.INFO, "Fusion Token: Coincide con Redis, sesion iniciada.");
        }

        // 8) Respuesta
        Map<String, Object> body = new HashMap<>();
        body.put(TOKEN_TEMPORAL, tokenTemp);
        body.put(CADENA_CORREO, correo);
        response.setStatus(200);
        response.setContentType(TIPODECONTENIDO_JSON);
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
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