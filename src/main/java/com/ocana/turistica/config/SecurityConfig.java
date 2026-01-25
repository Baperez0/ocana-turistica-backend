package com.ocana.turistica.config;

import com.ocana.turistica.security.JwtAuthenticationEntryPoint;
import com.ocana.turistica.security.JwtAuthenticationFilter;
import com.ocana.turistica.security.RateLimitingFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Autowired
    private RateLimitingFilter rateLimitingFilter;

    @Value("${security.bcrypt-strength:12}")
    private int bcryptStrength;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(bcryptStrength);
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitar CSRF para API REST stateless
            .csrf(csrf -> csrf.disable())
            
            // Configurar manejo de excepciones
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            
            // Configurar sesiones como stateless
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Configurar headers de seguridad
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubDomains(true)
                )
                .referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
            )
            
            // Configurar autorización de requests - ORDEN IMPORTA!
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos - Monitoreo (PRIMERO)
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                
                // Endpoints públicos - Archivos estáticos
                .requestMatchers("/uploads/**").permitAll()

                // Endpoints públicos - Autenticación
                .requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/forgot-password", 
                               "/api/auth/reset-password", "/api/auth/verify-email").permitAll()
                
                // Endpoints públicos - Testing
                .requestMatchers("/api/test/**").permitAll()

                // Endpoints públicos - Documentación
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**").permitAll()

                // Endpoints públicos - Lectura (GET only)
                .requestMatchers(HttpMethod.GET, "/api/categories/**", "/api/spots/**", "/api/hotels/**", 
                               "/api/restaurants/**", "/api/events/**", "/api/search/**", "/api/reviews/**").permitAll()

                // Endpoints protegidos - Usuario autenticado
                .requestMatchers("/api/auth/me", "/api/auth/logout", "/api/auth/refresh-token").authenticated()
                .requestMatchers("/api/users/me/**").authenticated()
                .requestMatchers("/api/favorites/**", "/api/visited/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/reviews/**").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/reviews/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").authenticated()
                .requestMatchers("/api/files/**").authenticated()

                // Endpoints de administración - Solo ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/actuator/metrics/**", "/actuator/env/**", "/actuator/configprops/**", 
                               "/actuator/beans/**", "/actuator/mappings/**").hasRole("ADMIN")

                // Cualquier otro endpoint requiere autenticación
                .anyRequest().authenticated()
            );

        // Agregar filtros personalizados
        http.addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
