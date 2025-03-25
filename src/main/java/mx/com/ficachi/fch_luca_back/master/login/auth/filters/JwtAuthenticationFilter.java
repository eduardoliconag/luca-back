package mx.com.ficachi.fch_luca_back.master.login.auth.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase encargada de validar las credenciales que se reciben cuando un usuario se loggea.
 */
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter{

    private final SessionService sessionServ;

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
            body.put("error", e);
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

        String tokenTemp, tokenMn;
        String requestUserAgent = request.getHeader("User-Agent"); // Obtenemos la cabecera que guarda el tipo de dispositivo con el que se inicio sesión.
        String correo = ((org.springframework.security.core.userdetails.User) authResult.getPrincipal())
                .getUsername();

        if (sessionServ.isUserLoggedIn(correo, true) && sessionServ.isUserLoggedIn(correo, false)) { // Si el usuario tiene el token Main y Temporal activos en Redis.
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of("error", "3")));
            return;
        } else if(!sessionServ.isUserLoggedIn(correo, true)) { // Si el usuario no tiene el token Main activo en Redis.
            tokenTemp = TokenJwtConfig.generateTemporalToken(correo);
            tokenMn = TokenJwtConfig.generateMainToken(correo);
            sessionServ.registerSession(correo, tokenTemp, tokenMn);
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

        sessionServ.registerSessionFusion(tokenMn, tokenTemp, requestUserAgent, correo);
        sessionServ.eliminarTknRecp(correo);
        sessionServ.actualizarUltimaConexión(correo);
        body.put("TokenTemporal", tokenTemp);
        body.put("TokenPrincipal", tokenMn);
        body.put("Correo", correo);
        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(200);
        response.setContentType("application/json");
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, // Metodo de Autenticacion Fallida
            AuthenticationException failed) throws IOException, ServletException {

        Map<String, Object> body = new HashMap<>();
        body.put("message", "Error en la autenticacion username o password incorrecto!");
        body.put("error", failed.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setStatus(401);
        response.setContentType("application/json");
    }
    
}