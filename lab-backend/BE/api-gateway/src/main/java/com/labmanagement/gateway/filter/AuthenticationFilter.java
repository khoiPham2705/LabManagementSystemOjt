package com.labmanagement.gateway.filter;

import java.util.Arrays;
import java.util.List;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;

import com.labmanagement.gateway.util.JwtUtil;

/**
 * Gateway filter to extract user info from JWT cookie and add to request headers
 * This allows downstream services to access user information without validating JWT themselves
 */
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtUtil jwtUtil;
    
    // Public endpoints that don't require authentication
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
        "/api/auth/login",
        "/api/auth/register",
        "/api/auth/verify-otp",
        "/api/auth/resend-otp",
        "/api/auth/forgot-password",
        "/api/auth/forgot-password/resend-otp",
        "/api/auth/forgot-password/verify-otp",
        "/api/auth/reset-password"
    );

    public AuthenticationFilter(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            
            // Skip authentication for public endpoints
            if (isPublicEndpoint(path)) {
                return chain.filter(exchange);
            }
            
            // Get JWT token from cookie (cookie name is "token" from IAM service)
            MultiValueMap<String, HttpCookie> cookies = request.getCookies();
            HttpCookie jwtCookie = cookies.getFirst("token");
            
            if (jwtCookie == null) {
                // No token for protected endpoint
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }
            
            String token = jwtCookie.getValue();
            
            // Validate token
            if (!jwtUtil.isTokenValid(token)) {
                ServerHttpResponse response = exchange.getResponse();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return response.setComplete();
            }
            
            // Extract user info from token
            String userId = jwtUtil.extractUserId(token);
            String email = jwtUtil.extractEmail(token);
            String role = jwtUtil.extractRole(token);
            String privileges = jwtUtil.extractPrivileges(token);
            
            // DEBUG: Log extracted values
            System.out.println("DEBUG Gateway - userId: " + userId);
            System.out.println("DEBUG Gateway - email: " + email);
            System.out.println("DEBUG Gateway - role: " + role);
            System.out.println("DEBUG Gateway - privileges: " + privileges);
            
            // Add user info AND Authorization header with Bearer token to request headers for downstream services
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-ID", userId)
                    .header("X-User-Email", email)
                    .header("X-User-Role", role)
                    .header("X-User-Privileges", privileges)
                    .header("Authorization", "Bearer " + token)
                    .build();
            
            return chain.filter(exchange.mutate().request(modifiedRequest).build());
        };
    }
    
    /**
     * Check if the endpoint is public (no authentication required)
     */
    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream()
                .anyMatch(path::startsWith);
    }

    public static class Config {
        // Configuration properties if needed
    }
}
