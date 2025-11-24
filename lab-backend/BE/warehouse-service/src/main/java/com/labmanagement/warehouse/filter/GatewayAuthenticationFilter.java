package com.labmanagement.warehouse.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.labmanagement.warehouse.util.GatewayUserUtil;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter to extract user information from API Gateway headers or JWT token
 * and set Spring Security authentication context
 */
@Component
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    private static final String JWT_SECRET = "supersecret_key_for_jwt_token_generation_must_be_at_least_256_bits";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String requestURI = request.getRequestURI();
        
        // Skip authentication for Swagger/actuator endpoints
        if (requestURI.contains("/swagger-ui") || 
            requestURI.contains("/v3/api-docs") || 
            requestURI.contains("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Try to get user info from Gateway headers first
        String userId = request.getHeader("X-User-ID");
        
        // If no Gateway headers, try to parse JWT token (for Swagger/direct access)
        if (userId == null) {
            String token = extractToken(request);
            if (token != null) {
                try {
                    Claims claims = Jwts.parserBuilder()
                        .setSigningKey(Keys.hmacShaKeyFor(JWT_SECRET.getBytes()))
                        .build()
                        .parseClaimsJws(token)
                        .getBody();
                    
                    userId = claims.getSubject();
                    @SuppressWarnings("unchecked")
                    List<String> privileges = claims.get("privileges", List.class);
                    
                    if (userId != null) {
                        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                        if (privileges != null) {
                            privileges.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
                        }
                        
                        // For inter-service communication, ensure basic authorities are present
                        // This allows internal service calls to work even if user doesn't have specific privileges
                        // if (!authorities.isEmpty() || token != null) {
                        //     // Add VIEW authorities for inter-service calls if not already present
                        //     if (authorities.stream().noneMatch(a -> a.getAuthority().startsWith("VIEW_"))) {
                        //         authorities.add(new SimpleGrantedAuthority("VIEW_INSTRUMENT"));
                        //         authorities.add(new SimpleGrantedAuthority("VIEW_UNIT"));
                        //     }
                        // }
                        
                        UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(userId, token, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                } catch (Exception e) {
                    // Invalid token, continue without authentication
                }
            }
        } else {
            // Use Gateway headers and try to extract token for inter-service calls
            String token = extractToken(request);
            GatewayUserUtil.setAuthentication(request);
            
            // If token exists, update authentication to include it as credential
            if (token != null) {
                var auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null) {
                    UsernamePasswordAuthenticationToken newAuth = 
                        new UsernamePasswordAuthenticationToken(auth.getPrincipal(), token, auth.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(newAuth);
                }
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String extractToken(HttpServletRequest request) {
        // Try Authorization header
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        // Try cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        
        return null;
    }
}
