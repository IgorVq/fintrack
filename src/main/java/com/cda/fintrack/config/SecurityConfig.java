package com.cda.fintrack.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.cda.fintrack.security.JwtAuthFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/api/auth/login", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/transactions/**")
                        .hasAnyRole("COMPTABLE", "MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/transactions/*/validate").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.POST, "/api/transactions/*/finalize").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/transactions").hasRole("COMPTABLE")
                        .requestMatchers(HttpMethod.PUT, "/api/transactions/**").hasRole("COMPTABLE")
                        .requestMatchers(HttpMethod.DELETE, "/api/transactions/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reports")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/api/audit-logs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/transaction-validations/**")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/api/transaction-validations/**").denyAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
