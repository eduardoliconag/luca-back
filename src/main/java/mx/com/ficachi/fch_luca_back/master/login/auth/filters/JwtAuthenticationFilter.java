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
import org.springframework.security.authentication.BadCredentialsException;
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
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final SessionService sessionServ;

    @Autowired
    private SessionNotifier sessionNotifier;

    @Autowired
    private UsuarioService userService;

    private static final Logger log = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        this.sessionServ = sessionServ;
        setAuthenticationManager(authenticationManager);
    }

    /**
     * Recibe la solicitud para luego extraer los datos y crear un objeto de tipo Usuario y finalizar autenticando
     * estos datos.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {

        Usuario user;
        String correo;
        String password;

        try {
            user = new ObjectMapper().readValue(request.getInputStream(), Usuario.class);
            correo = user.getCorreo();
            password = user.getPassword();

        } catch (IOException e) {
            throw new BadCredentialsException("Error leyendo credenciales", e);
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(correo, password);
        return getAuthenticationManager().authenticate(authToken);
    }

    /**
     * Se usa cuando el token se creó correctamente, y valída con los tokens de redis si la cuenta está activa para
     * aplicar duplicidad.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain, Authentication authResult) throws IOException {
        String correo = ((User) authResult.getPrincipal()).getUsername(); //DEVUELVE EL CORREO DEL USUARIO QUE SE ESTÁ LOGUEANDO
        String ua = request.getHeader(CADENA_USERAGENT); //SE TRAE EL NAVEGADOR QUE ESTÁ APLICANDO
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr(); // FORZA EL SETEO DE LA IP
        List<Object> sesiones = sessionServ.getSessions(correo); // TRAE LA LISTA DE SESSIONES DE REDIS
        int current = (sesiones != null) ? sesiones.size() : 0;

        if (current >= 1) { // SI YA TIENE UNA SESION ACTIVA, CANCELA LA SESSIÓN
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(TIPODECONTENIDO_JSON);
            response.getWriter().write(new ObjectMapper()
                    .writeValueAsString(Map.of(KEY_ERROR, CODIGO_EXISTENTE, KEY_MENSAJE, MENSAJE_ERROR_LIMITE_SESIONES)));
            return;
        }

        String uuid;
        String tokenTemp;
        uuid = SessionService.getCookieValue(request, CADENA_UUID); // TRAE EL UUID
        if (uuid != null && current == 0) { // AQUÍ INTENTA RECUPERAR EL TOKEN TEMPORAL, EXISTE PORQUE YA HAY UUID
            tokenTemp = sessionServ.getTempToken(correo + uuid);
        } else { // SI NO HAY LO CREA PARA EL PRIMER INICIO DE SESION
            uuid = ":" + UUID.randomUUID();
            tokenTemp = TokenJwtConfig.generateTemporalToken(correo + uuid);
        }

        if(uuid != null && tokenTemp == null && current == 0) {
            tokenTemp = TokenJwtConfig.generateTemporalToken(correo + uuid);
        }

        sessionServ.registerSession(correo, uuid, tokenTemp);
        Map<String, Object> permisos = userService.obtenerPermisosByCorreo(correo);
        sessionServ.registerPermisos(correo, permisos);
        sessionServ.addSession(correo, uuid);

        if (current == 1) {
            String sessionA = sessionServ.getPrimarySessionFromList(correo); // LINDEX 0
            if (sessionA != null && !sessionA.isEmpty()) {
                Map<String, Object> infoB = Map.of("ip", ip, "ua", ua);
                sessionNotifier.notificarOtraSesion(correo, sessionA, uuid, infoB);
                tiempoDeGraciaSesionA(correo, sessionA, response);
            }
        }

        sessionServ.eliminarTknRecp(correo);
        SessionService.eliminarCookiesRecuperacion(response);
        sessionServ.actualizarUltimaConexion(correo);
//        SessionService.setCookie(response, TOKEN_MAIN, tokenMn, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
//        SessionService.setCookie(response, TOKEN_FUSION, fusion, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, CADENA_UUID, uuid, TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_TEMPORAL, tokenTemp, TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
//        if (sessionServ.getFusionToken(correo + uuid)
//                .equals(SessionService.getCookieValue(request, TOKEN_FUSION))) {
//            log.log(Level.INFO, "Fusion Token: Coincide con Redis, sesión iniciada.");
//        }

        Map<String, Object> body = new HashMap<>();
        body.put(KEY_TOKENTEMPORAL, tokenTemp);
        body.put(CADENA_CORREO, correo);
        response.setStatus(200);
        response.setContentType(TIPODECONTENIDO_JSON);
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
    }

    /**
     * Metodo que se encarga de iniciar el tiempo de gracia para la sesión A
     * Esto regenera los 3 tokens de la sesión A, a un tiempo de 15 minutos
     * para que cuando acabe este tiempo, si no hay una respuesta de parte de la sesión A
     * se va a cerrar su sesión
     * @param correo el correo del usuario
     * @param sessionA el uiid de la sesión A para identificarlo
     * @param response la respuesta que se le va a enviar al usuario
     */
    private void tiempoDeGraciaSesionA(String correo, String sessionA, HttpServletResponse response) {
        String fusionA = sessionServ.getFusionToken(correo + sessionA);
        String tempA = sessionServ.getTempToken(correo + sessionA);
        String mainA = sessionServ.getMainToken(correo + sessionA);
        if (fusionA == null) return;

        if (tempA != null) {
            sessionServ.registerSessionTemp(correo + sessionA, tempA);
        } else {
            tempA = TokenJwtConfig.generateTemporalToken(correo);
            sessionServ.registerSessionTemp(correo + sessionA, tempA);
        }
        if (mainA != null) {
            sessionServ.registerSessionMain(correo + sessionA, mainA, false);
        } else {
            mainA = TokenJwtConfig.generateMainToken(correo);
            sessionServ.registerSessionMain(correo + sessionA, mainA, false);
        }
        sessionServ.registerSessionFusionActivo(correo + sessionA, fusionA, response, false);
        sessionNotifier.notificarTiempoDeGracia(correo, sessionA);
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