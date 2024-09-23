package mx.com.ficachi.master.multitenant.config.filters;


import io.jsonwebtoken.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.master.multitenant.models.entities.TenantContext;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro para gestionar el contexto del tenant
 */
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, java.io.IOException {
        filterChain.doFilter(request,response);
    }
}