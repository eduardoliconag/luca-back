package mx.com.ficachi.fch_luca_back.master.login.auth;

import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtAuthenticationFilter;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtValidationFilter;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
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

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(AuthenticationManager authenticationManager) {
        return new JwtAuthenticationFilter(authenticationManager, sessionService());
    }

    @Bean
    public SessionService sessionService() {
        return new SessionService(redisTemplate);
    }

    @SuppressWarnings("removal")
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        String pattern = "/fch-luca/**";
        http
                .authorizeRequests()
                .requestMatchers(HttpMethod.GET, pattern).permitAll()
                .requestMatchers(HttpMethod.POST, pattern).permitAll()
                .requestMatchers(HttpMethod.DELETE, pattern).permitAll()
                .requestMatchers(HttpMethod.PUT, pattern).permitAll()
                .requestMatchers(HttpMethod.OPTIONS, pattern).permitAll()
                .requestMatchers(
                        "/login",
                        "/fch-luca/login",
                        "/login",
                        "/fch-luca/login",
                        "/fch-luca/s-validation/forgot-password",
                        "/fch-luca/token/sesion-activa",
                        "/fch-luca/token/inactividad",
                        "/fch-luca/token/reconexion",
                        "/fch-luca/s-validation/validation-code",
                        "/fch-luca/s-validation/reset-password",
                        "/fch-luca/s-validation/obtenerNombre",
                        "/fch-luca/cfdi/seguimiento-subida"
                ).permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilter(jwtAuthenticationFilter(authenticationManager))
                .addFilter(new JwtValidationFilter(authenticationManager, sessionService()))
                .csrf().disable()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .cors().configurationSource(corsConfigurationSource());
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "http://192.168.80.57:4300",
                "http://192.168.81.129:4200",
                "http://localhost",
                "http://192.168.80.57",
                "http://163.192.157.166",
                "http://www.luca.fch.mx",
                "https://www.luca.fch.mx",
                "https://luca.fch.mx"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    FilterRegistrationBean<CorsFilter> corsFilter() {
        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(corsConfigurationSource()));
        bean.setOrder(0);
        return bean;
    }
}
