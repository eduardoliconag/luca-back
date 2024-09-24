package mx.com.ficachi.fch_luca_back.master.login.auth;


import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtAuthenticationFilter;
import mx.com.ficachi.fch_luca_back.master.login.auth.filters.JwtValidationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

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
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception { // Filter chain, otorga permisos a las Apis listadas
                return http.authorizeHttpRequests()
                //.requestMatchers(HttpMethod.GET, "/fch-fiscal/**").hasAnyRole("USER")
                //.requestMatchers(HttpMethod.POST, "/fch-fiscal/**").hasAnyRole("USER")
                //.requestMatchers(HttpMethod.DELETE, "/fch-fiscal/**").hasAnyRole("USER")
                //.requestMatchers(HttpMethod.PUT, "/fch-fiscal/**").hasAnyRole("USER")
                .requestMatchers(HttpMethod.GET, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/fch-luca/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/fch-luca/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .addFilter(new JwtAuthenticationFilter(authenticationConfiguration.getAuthenticationManager()))
                .addFilter(new JwtValidationFilter(authenticationConfiguration.getAuthenticationManager()))
                .csrf(config -> config.disable())
                .sessionManagement(managment -> managment.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();

    }
}
