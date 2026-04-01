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

    /**
     * Inyección de una clase de autenticación propia de springframework.
     */
    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    /**
     * Inyección de la clase para la comunicación con Redis.
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Encriptación de una contraseña.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Administrador de autenticación.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Contiene los métodos para la validación de los tokens jwt.
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(AuthenticationManager authenticationManager) {
        return new JwtAuthenticationFilter(authenticationManager, sessionService());
    }

    /**
     * Contiene los métodos para comunicarse con redis.
     */
    @Bean
    public SessionService sessionService() {
        return new SessionService(redisTemplate);
    }
    @SuppressWarnings("removal")
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        String pattern = "/fch-luca/**";
        http
                .authorizeRequests() // Configura permisos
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
                    "/fch-luca/s-validation/forgot-password"
                ).permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers(
                        "/fch-luca/token/sesion-activa",
                        "/fch-luca/token/inactividad",
                        "/fch-luca/token/reconexion",
                        "/fch-luca/s-validation/forgot-password",
                        "/fch-luca/s-validation/validation-code",
                        "/fch-luca/s-validation/reset-password",
                        "/fch-luca/s-validation/obtenerNombre",
                        "/fch-luca/cfdi/seguimiento-subida"
                ).permitAll()
//                .requestMatchers("/ws/**", "/ws-sockjs/**", "/app/**", "/topic/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilter(jwtAuthenticationFilter(authenticationManager)) // Usar el Bean de JwtAuthenticationFilter
                .addFilter(new JwtValidationFilter(authenticationManager, sessionService())) // Filtro de autenticación JWT
                .csrf().disable() // Deshabilitar CSRF
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Estado sin sesión
                .and()
                .cors().configurationSource(corsConfigurationSource()); // Aplicar la configuración de CORS
        return http.build(); // Llamada a build() para completar la configuración
    }

    /**
     * Method para validar quien tiene acceso al sistema.
     */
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
        //config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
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