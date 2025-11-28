package com.labmanagement.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchange -> exchange
                // IAM Service - Public authentication endpoints (no JWT required)
                .pathMatchers("/api/auth/login").permitAll()
                .pathMatchers("/api/auth/register").permitAll()
                .pathMatchers("/api/auth/verify").permitAll()           // Email verification by token
                .pathMatchers("/api/auth/verify-otp").permitAll()       // Email verification by OTP
                .pathMatchers("/api/auth/resend-otp").permitAll()
                .pathMatchers("/api/auth/forgot-password").permitAll()
                .pathMatchers("/api/auth/forgot-password/**").permitAll()
                .pathMatchers("/api/auth/reset-password").permitAll()
                
                // IAM Service - Protected endpoints (require JWT)
                .pathMatchers("/api/auth/me").authenticated()
                .pathMatchers("/api/auth/change-password").authenticated()
                .pathMatchers("/api/users/**").authenticated()
                .pathMatchers("/api/roles/**").permitAll()              // TODO: Change to authenticated() after testing
                .pathMatchers("/api/privileges/**").authenticated()
                
                // Warehouse service - reagents and instruments
                .pathMatchers("/api/warehouses/**").permitAll()         // TODO: Add proper authentication
                
                // Instrument service
                .pathMatchers("/api/instruments/**").permitAll()        // TODO: Add proper authentication
                
                // Patient service
                .pathMatchers("/api/patients/**").permitAll()           // TODO: Add proper authentication
                .pathMatchers("/api/medical-records/**").permitAll()    // TODO: Add proper authentication
                
                // Test order service
                .pathMatchers("/api/test-orders/**").permitAll()        // TODO: Add proper authentication
                .pathMatchers("/api/test-results/**").permitAll()       // TODO: Add proper authentication
                .pathMatchers("/api/test-catalogue/**").permitAll()     // TODO: Add proper authentication
                
                // Monitoring service
                .pathMatchers("/api/logs/**").permitAll()               // TODO: Add proper authentication
                
                // Eureka and actuator
                .pathMatchers("/eureka/**").permitAll()
                .pathMatchers("/actuator/**").permitAll()
                
                // All other requests require authentication
                .anyExchange().authenticated()
            );

        return http.build();
    }
}
