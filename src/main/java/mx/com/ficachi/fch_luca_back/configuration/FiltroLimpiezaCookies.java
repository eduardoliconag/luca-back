package mx.com.ficachi.fch_luca_back.configuration;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;

import java.io.IOException;

@WebFilter("/*")
public class FiltroLimpiezaCookies implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Aquí puedes agregar configuración si lo necesitas
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // Limpiar cookies
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Aquí se llaman las funciones que eliminan las cookies
        SessionService.eliminarCookies(httpResponse);

        // Continuar con la cadena de filtros
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Aquí puedes liberar recursos si lo necesitas
    }
}
