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
        System.out.println();
        if(TenantContext.getListaDeConexiones().get(TenantContext.getCurrentUser()) == null){
            System.out.println("            Tenant Default (Solicitud)            ");
            TenantContext.setCurrentTenant(TenantContext.GENERALDB);
        } else {
            System.out.println("            Tenant Listado (Solicitud)            ");
            TenantContext.setCurrentTenant(TenantContext.getListaDeConexiones().get(
                    TenantContext.getCurrentUser()).toString());
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}