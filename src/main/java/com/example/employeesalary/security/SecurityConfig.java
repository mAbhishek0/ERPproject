package com.example.employeesalary.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

/**
 * Spring Security configuration for the service (Spring Security 6 / Boot 3).
 *
 * Responsibilities:
 * - Registers a {@link SecurityFilterChain} with stateless request handling for
 * API
 * calls while still allowing a server session to support the OAuth handshake.
 * - Permits public endpoints used by the login flow (/oauth2/*, auth/login,
 * auth/refresh) and static assets while requiring authentication for the rest.
 * - Enables CORS for the React dev origin (http://localhost:3000) and common
 * headers. Adjust this in production.
 * - Inserts {@link JwtAuthenticationFilter} before
 * UsernamePasswordAuthenticationFilter
 * so requests are authenticated via either Authorization: Bearer (internal JWT)
 * or the Google id_token HttpOnly cookie (OAuth).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

                http
                                // Enable session management for OAuth2 flow
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                                // Authorization rules
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers(
                                                                "/",
                                                                "/api/auth/login", // Allow login endpoint without
                                                                                   // authentication
                                                                "/api/auth/refresh", // Allow token refresh endpoint
                                                                "/api/signout", // Allow logout endpoint
                                                                "/oauth2/login",
                                                                "/oauth2/callback",
                                                                "/login",
                                                                "/signout",
                                                                "/actuator/health",
                                                                "/index.html",
                                                                "/favicon.ico",
                                                                "/css/**",
                                                                "/js/**",
                                                                "/images/**",
                                                                "/uploads/**",
                                                                "/webjars/**")
                                                .permitAll()
                                                .anyRequest().authenticated())

                                // Basic CORS & headers config (can be customized)
                                .cors(Customizer.withDefaults())
                                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                                // Move Spring Security's own logout endpoint off /logout to avoid conflicts
                                .logout(logout -> logout.logoutUrl("/_spring_logout"));

                // Register JWT filter before UsernamePasswordAuthenticationFilter
                http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowCredentials(true);
                config.setAllowedOrigins(List.of("http://localhost:3000"));
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                config.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type", "X-Requested-With"));
                config.setExposedHeaders(List.of("Content-Disposition"));
                config.setMaxAge(3600L);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", config);
                return source;
        }
}
