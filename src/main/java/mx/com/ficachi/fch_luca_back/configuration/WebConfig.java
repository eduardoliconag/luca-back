package mx.com.ficachi.fch_luca_back.configuration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig {

    @Bean
    public FilterRegistrationBean<FiltroLimpiezaCookies> loggingFilter() {
        FilterRegistrationBean<FiltroLimpiezaCookies> registrationBean = new FilterRegistrationBean<>();

        // Registrar el filtro para todas las rutas
        registrationBean.setFilter(new FiltroLimpiezaCookies());
        registrationBean.addUrlPatterns("/"); // Asegura que el filtro se aplique a todas las rutas
        return registrationBean;
    }
}
