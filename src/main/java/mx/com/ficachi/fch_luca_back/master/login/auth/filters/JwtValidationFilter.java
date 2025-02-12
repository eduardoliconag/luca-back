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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

 
public class JwtValidationFilter extends BasicAuthenticationFilter {

    private final SessionService sessionServ;

    public JwtValidationFilter(AuthenticationManager authenticationManager, SessionService sessionServ) {
        super(authenticationManager);
        this.sessionServ = sessionServ;
    }
    /**
     * Metodo utilizado internamente por spring
     * con el cual se valida que el token de
     * autenticacion sea correcto.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {
        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION); // Cabecera que contiene el Token Bearer.
        String reqUri = request.getRequestURI(); // Dirección del EndPoint al que se dirige la solicitud.

        if(header == null || !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)){ // Si el token es invalido.
            chain.doFilter(request, response);
            return;
        }

        if (reqUri.contains("reconexion") && reconexionMain(request, response, chain, header)) { // Si la solicitud es una reconexión y paso los filtros.
            return;
        }

        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, ""); // Token recortado proveniente del Token Bearer recibido.

        try {
            Claims claims = TokenJwtConfig.parseToken(token);

            String username = claims.getSubject(); // Correo de quien manda la solicitud.

            if (!sessionServ.isUserLoggedIn(username, false)) { // Si el usuario no tiene un Token Temporal registrado en Redis.
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of("error", "Token Temporal" +
                        " Caducado, inicie sesion nuevamente.")));
                return;
            }

            if (!token.equals(sessionServ.getTempToken(username))) { // Si el token del usuario que se tiene en Redis no es el mismo que el que se recibio.
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(new ObjectMapper().writeValueAsString(Map.of("error", "Token Temporal Invalido.")));
                return;
            }

            UsernamePasswordAuthenticationToken authtentication = new UsernamePasswordAuthenticationToken(username, null,
                    Collections.emptyList()); // Indicamos que las solicitudes de este usuario son validas.
            SecurityContextHolder.getContext().setAuthentication(authtentication);

            chain.doFilter(request, response);
        } catch(JwtException e) {
            Map<String, String> body = new HashMap<>();
            body.put("error", e.getMessage());
            body.put("message", "El token JWT no es valido");
            response.getWriter().write(new ObjectMapper().writeValueAsString(body));
            response.setStatus(401);
            response.setContentType("application/json");
        }
    }

    /**
     * Funcionara solo si el token de autenticacion es main y no un temporal, nos permite recuperar nuevos token main y
     *  temporal despues de validar varios datos.
     */
    private Boolean reconexionMain(HttpServletRequest request, HttpServletResponse response, FilterChain chain, String header) throws IOException, ServletException {
        if (header == null || !header.startsWith(TokenJwtConfig.PREFIX_TOKEN)) { // Si la cabecera recibida no es valida.
            return false;
        }
        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, "").trim(); // Token recortado proveniente del Token Bearer recibido.

        if(token.isEmpty()){
            return false;
        }

        int firstAt = token.indexOf("@"); // Ubicación del primer @ en el token recibido.
        int secondAt = token.indexOf("@", firstAt + 1); // Ubicación del segundo @ en el token recibido.


        if (firstAt == -1 || secondAt == -1) { // Si el token recibido no tiene 2 @.
            return false;
        }
        String usuario = token.substring(0, secondAt); // Recortamos el token recibido para extraer el usuario usando la ubicación del segundo @.
        String tokenValido = token.substring(secondAt + 1); // Recortamos el token recibido para extraer el tTken Main usando la unicación del segundo @.

        if (sessionServ.isUserLoggedIn(usuario, false)) { // Si el usuario tiene un Token Temporal activo en Redis.
            return false;
        }

        String fusionTokenStored = sessionServ.getFusionToken(usuario); // Obtención del Token Fusiin proveniente de Redis.

        if (fusionTokenStored != null && tokenValido.equals(fusionTokenStored.substring(0, fusionTokenStored.indexOf("@")))) { // Si existe el Token Fusion en Redis y la parte del mismo que tiene el ultimo Token Main registrado coincide con el recibido por medio de la solicitud.

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(tokenValido, null, Collections.emptyList()); // Indicamos que las solicitudes de este usuario son validas.

            SecurityContextHolder.getContext().setAuthentication(authToken);
            chain.doFilter(request, response);
            return true;
        }

        return false;
    }

}