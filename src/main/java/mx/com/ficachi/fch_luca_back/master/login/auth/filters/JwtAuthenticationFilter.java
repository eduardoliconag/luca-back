package mx.com.ficachi.fch_luca_back.master.login.auth.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

/**
 * Clase encargada de validar las credenciales que se reciben cuando un usuario se loggea.
 */
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter{

    private final SessionService sessionServ;

    @Autowired
            private UsuarioService userService;

    Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        this.sessionServ = sessionServ;
        setAuthenticationManager(authenticationManager);
    }

    /**
     * Recibe la solucitus para luego extraer los datos y crear un objeto de tipo Usuario y finalizar autenticando
     *  estos datos.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {

        Usuario user = null;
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
            Authentication authResult) throws IOException, ServletException {

        String tokenTemp = "", tokenMn = "";
        String requestUserAgent = request.getHeader(CADENA_USERAGENT); // Obtenemos la cabecera que guarda el tipo de dispositivo con el que se inicio sesión.
        String correo = ((User) authResult.getPrincipal())
                .getUsername();
        Map<String, Object> permisos = userService.obtenerPermisosByCorreo(correo);

        boolean hasActiveSession = sessionServ.isUserLoggedIn(correo, true) && sessionServ.isUserLoggedIn(correo, false);
        boolean hasCookies = SessionService.getCookieValue(request, TOKEN_TEMPORAL) != null
                && SessionService.getCookieValue(request, TOKEN_MAIN) != null;

        if (hasActiveSession) {
            if(hasCookies) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of(KEY_ERROR, CODIGO_EXISTENTE)));
                return;
            }else {
                sessionServ.logoutUser(correo);
            }
//        if (sessionServ.isUserLoggedIn(correo, true) && sessionServ.isUserLoggedIn(correo, false)) { // Si el usuario tiene el token Main y Temporal activos en Redis.
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of(KEY_ERROR, CODIGO_EXISTENTE)));
//            return;
        } else if(!sessionServ.isUserLoggedIn(correo, true)) { // Si el usuario no tiene el token Main activo en Redis.
            tokenTemp = TokenJwtConfig.generateTemporalToken(correo);
            tokenMn = TokenJwtConfig.generateMainToken(correo);
            sessionServ.registerSession(correo, tokenTemp, tokenMn);
            sessionServ.registerPermisos(correo, permisos);
        } else { // Si el usuario tiene el token Main activo en Redis.
            tokenTemp = TokenJwtConfig.generateTemporalToken(correo);
            if(sessionServ.getSessionTTL(correo, true) < SessionService.TIME_FOR_NEW_MNTKN){ // Si el token que se encuentra activo tiene un tiempo de vida menor al establecido.
                tokenMn = TokenJwtConfig.generateMainToken(correo);
                sessionServ.registerSessionMain(correo, tokenMn);
            } else {
                tokenMn = sessionServ.getMainToken(correo);
            }
            sessionServ.registerSessionTemp(correo, tokenTemp);
        }
        Map<String, Object> body = new HashMap<>();

        String ip = request.getHeader("X-Forwarded-For"); // Si usas proxy, nginx, etc.
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr(); // IP directa si no hay proxy
        }
        String fusionToken = sessionServ.registerSessionFusion(tokenMn, tokenTemp, requestUserAgent, correo, ip, null);
        sessionServ.eliminarTknRecp(correo);
        SessionService.eliminarCookiesRecuperacion(response);
        sessionServ.actualizarUltimaConexion(correo);
        SessionService.setCookie(response, TOKEN_TEMPORAL, tokenTemp, (int) TokenJwtConfig.TEMPORAL_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_MAIN, tokenMn, (int) TokenJwtConfig.MAIN_TOKEN_EXPIRATION);
        SessionService.setCookie(response, TOKEN_FUSION, fusionToken, 3600); // 61 mins

        if(sessionServ.getFusionToken(correo).equals(SessionService.getCookieValue(request,TOKEN_FUSION))) {
            logger.log(Level.INFO, "Fusion Token: Coincide con Redis, sesion iniciada.");
        }
        body.put(TOKEN_TEMPORAL, tokenTemp);
        body.put(CADENA_CORREO, correo);
        logger.log(Level.INFO, "Sesion iniciada: " + Map.of(KEY_TOKENPRINCIPAL, tokenMn, KEY_TOKENTEMPORAL, tokenTemp, TOKEN_FUSION, fusionToken));
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(200);
        response.setContentType(TIPODECONTENIDO_JSON);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, // Metodo de Autenticacion Fallida
            AuthenticationException failed) throws IOException, ServletException {

        Map<String, Object> body = new HashMap<>();
        body.put(KEY_MENSAJE, MENSAJE_ERROR_AUTENTICACION);
        body.put(KEY_ERROR, failed.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(401);
        response.setContentType(TIPODECONTENIDO_JSON);
    }
    
}