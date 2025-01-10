package mx.com.ficachi.fch_luca_back.master.multitenant.config.filters;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.auth.TokenJwtConfig;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Filtro para gestionar el contexto del tenant
 */
@Component
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, java.io.IOException {

        String header = request.getHeader(TokenJwtConfig.HEADER_AUTHORIZATION);
        String token = header.replace(TokenJwtConfig.PREFIX_TOKEN, "");
        TenantContext.setCurrentUser(token);
        TenantContext.setCurrentTenant(TenantContext.getListaDeConexiones().get(TenantContext.getCurrentUser()).toString());

        System.out.println("Usuario de la solicitud: " + TenantContext.getCurrentUser());
        System.out.println("Tenant de la solicitud: " + TenantContext.getListaDeConexiones().get(TenantContext.getCurrentUser()).toString());

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}