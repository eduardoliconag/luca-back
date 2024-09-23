package mx.com.ficachi.master.tiposDeTelefono.auth.filters;

import static mx.com.ficachi.master.login.auth.TokenJwtConfig.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

 
public class JwtValidationFilter extends BasicAuthenticationFilter {

    public JwtValidationFilter(AuthenticationManager authenticationManager) {
        super(authenticationManager);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        String header = request.getHeader(HEADER_AUTHORIZATION);

        /*
         * Si se recibe alguna cabecera o la cabecera recibida no inicia con "Bearer"
         * se realiza el filtro por chain.
        */
        if (header == null || !header.startsWith(PREFIX_TOKEN)) {	
            chain.doFilter(request, response);
            return;
        }

        String token = header.replace(PREFIX_TOKEN, "");
        byte[] tokenDecodeBytes = Base64.getDecoder().decode(token); // Se decodifica la cabecera recibida previamente
        String tokenDecode = new String(tokenDecodeBytes);

        String[] tokenArr = tokenDecode.split(":"); // Se hace split de : en el token (Asignados previamente)
        String secret = tokenArr[0];
        String correo = tokenArr[1];

        if (SECRET_KEY.equals(secret)) {

            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_USER")); // Se asigna al token el rol del usuario por medio de una lista

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(correo, null,
                    authorities); // Se construye el token de autenticacion del usuario ingresado y su rol

            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(request, response);
        } else {
            Map<String, String> body = new HashMap<>();
            body.put("message", "El token JWT no es valido!");

            response.getWriter().write(new ObjectMapper().writeValueAsString(body)); // Mensajes de error de token
            response.setStatus(403);
            response.setContentType("application/json");
        }
    }

}
