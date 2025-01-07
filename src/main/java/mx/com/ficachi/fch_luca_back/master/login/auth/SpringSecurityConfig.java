package mx.com.ficachi.fch_luca_back.master.login.auth;


import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtAuthenticationFilter;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtValidationFilter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SpringSecurityConfig {
    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    @SuppressWarnings("removal")
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests() // Configura permisos
                .requestMatchers(HttpMethod.GET, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/fch-luca/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilter(new JwtAuthenticationFilter(authenticationConfiguration.getAuthenticationManager())) // Filtro de autenticación JWT
                .addFilter(new JwtValidationFilter(authenticationConfiguration.getAuthenticationManager())) // Filtro de validación JWT
                .csrf().disable() // Deshabilitar CSRF
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Estado sin sesión
                .and()
                .cors().configurationSource(corsConfigurationSource()); // Aplicar la configuración de CORS
        return http.build(); // Llamada a build() para completar la configuración
    }
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "http://192.168.80.57:4300"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);  // Esto agrega una configuración de cacheo de pre-flight request
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);  // Asegúrate de que se aplique a todas las rutas
        return source;
    }
    @Bean
    FilterRegistrationBean<CorsFilter> corsFilter(){
        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(corsConfigurationSource()));
        bean.setOrder(0);
        return bean;
    }
}