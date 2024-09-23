package mx.com.ficachi.master.login.auth.filters;

import static mx.com.ficachi.master.login.auth.TokenJwtConfig.*;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

import ch.qos.logback.core.subst.Token;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.master.login.models.entities.Usuario;

public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter{

    private final AuthenticationManager authenticationManager;

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) // Metodo de intento de autenticación
            throws AuthenticationException {

        Usuario user = null;
        String correo = null;
        String password = null;
        
        try {
            user = new ObjectMapper().readValue(request.getInputStream(), Usuario.class); // Recoge los datos ingresados del usuario
            correo = user.getCorreo();
            password = user.getPassword();

        } catch (IOException e) {
            Map<String, Object> body = new HashMap<>();
            body.put("error", e);
        }
        
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(correo, password);
        return authenticationManager.authenticate(authToken); // Construye el token de autenticación y retorna el mismo
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, // Metodo de Autenticacion Exitosa
            Authentication authResult) throws IOException, ServletException {

        String correo = ((org.springframework.security.core.userdetails.User) authResult.getPrincipal())
                .getUsername();
        
        Map<String, Object> map = new HashMap<>();
        map.put("correo", correo);
        Claims claims = Jwts.claims().add(map).build();
        
        String token = Jwts.builder()
        		.claims(claims)
        		.subject(correo)
        		.signWith(TokenJwtConfig.SECRET_KEY)
        		.issuedAt(new Date())
        		.expiration(new Date(System.currentTimeMillis() + 36000000))
        		.compact();
        response.addHeader(TokenJwtConfig.HEADER_AUTHORIZATION, TokenJwtConfig.PREFIX_TOKEN + token);
        
        Map<String, Object> body = new HashMap<>();
        body.put("token", token);
        body.put("correo", correo);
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
