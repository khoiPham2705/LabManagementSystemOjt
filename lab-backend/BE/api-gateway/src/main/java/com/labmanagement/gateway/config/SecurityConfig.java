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
                // Public endpoints - no authentication required
                .pathMatchers("/api/iam/auth/**").permitAll()
                .pathMatchers("/api/iam/public/**").permitAll()
                
                // Warehouse service - reagents and instruments
                .pathMatchers("/api/warehouses/**").permitAll()
                
                // Instrument service
                .pathMatchers("/api/instruments/**").permitAll()
                
                // Patient service
                .pathMatchers("/api/patients/**").permitAll()
                
                // Test order service - medical records
                .pathMatchers("/api/test-orders/**").permitAll()
                
                // IAM service - accounts and roles
                .pathMatchers("/api/iam/**").permitAll()
                
                // Eureka and actuator
                .pathMatchers("/eureka/**").permitAll()
                .pathMatchers("/actuator/**").permitAll()
                
                // All other requests require authentication (future use)
                .anyExchange().permitAll()
            );

        return http.build();
    }
}
