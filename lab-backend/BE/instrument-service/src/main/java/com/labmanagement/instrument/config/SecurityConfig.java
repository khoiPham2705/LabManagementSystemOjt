// package com.labmanagement.instrument.config;

// import com.labmanagement.instrument.security.JwtAuthenticationFilter;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// import java.util.Arrays;
// import java.util.List;

// @Configuration
// @EnableWebSecurity
// @EnableMethodSecurity(prePostEnabled = true)
// public class SecurityConfig {

//     private final JwtAuthenticationFilter jwtAuthFilter;

//     @Value("${client.url}")
//     private String clientUrl;

//     public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
//         this.jwtAuthFilter = jwtAuthFilter;
//     }

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//             .csrf(csrf -> csrf.disable())
//             .sessionManagement(session -> 
//                 session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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

//     @Bean
//     public CorsConfigurationSource corsConfigurationSource() {
//         CorsConfiguration configuration = new CorsConfiguration();
//         configuration.setAllowedOrigins(Arrays.asList(clientUrl, "http://localhost:5173"));
//         configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
//         configuration.setAllowedHeaders(List.of("*"));
//         configuration.setExposedHeaders(Arrays.asList("Authorization"));
//         configuration.setAllowCredentials(true);
//         configuration.setMaxAge(3600L);
        
//         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//         source.registerCorsConfiguration("/**", configuration);
//         return source;
//     }
// }
