// package com.labmanagement.instrument.config;

// import com.labmanagement.instrument.security.JwtAuthenticationFilter;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


// @Configuration
// @EnableWebSecurity
// public class SecurityConfig {

//     private final JwtAuthenticationFilter jwtAuthFilter;

//     public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
//         this.jwtAuthFilter = jwtAuthFilter;
//     }

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             .csrf(csrf -> csrf.disable())
//             .authorizeHttpRequests(auth -> auth
//                 // --- EXPLICITLY PERMIT ALL UNSECURED ENDPOINTS ---
//                 .requestMatchers(
//                     "/actuator/**",
//                     "/public/ping",                    
//                     // 2. Swagger/OpenAPI Documentation Endpoints
//                     // OpenAPI JSON/YAML
//                     "/v3/api-docs/**",
//                     // Custom path for Swagger UI (from application.properties)
//                     "/api/docs",     
//                     // Custom path for Swagger UI assets 
//                     "/api/docs/**",
//                     // Standard Swagger paths (for consistency)
//                     "/api/swagger-ui.html", 
//                     "/api/swagger-ui/**",
//                     "/webjars/**"
//                 ).permitAll()
//                 // 3. Everything else requires a valid JWT token
//                 .anyRequest().authenticated()
//             )
//             // Make sure the JWT filter runs before the username/password filter
//             .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
//             // Disable default login form and basic auth
//             .formLogin(form -> form.disable())
//             .httpBasic(httpBasic -> httpBasic.disable());

//         return http.build();
//     }
// }
