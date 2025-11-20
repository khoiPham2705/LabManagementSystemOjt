package com.labmanagement.testorder.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class to extract user information from API Gateway headers
 * and set Spring Security context for @PreAuthorize to work
 */
public class GatewayUserUtil {

    private static final String HEADER_USER_ID = "X-User-ID";
    private static final String HEADER_USER_EMAIL = "X-User-Email";
    private static final String HEADER_USER_ROLE = "X-User-Role";
    private static final String HEADER_USER_PRIVILEGES = "X-User-Privileges";

    /**
     * Extract user ID from Gateway headers
     */
    public static String getUserId(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_ID);
    }

    /**
     * Extract user email from Gateway headers
     */
    public static String getUserEmail(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_EMAIL);
    }

    /**
     * Extract user role from Gateway headers
     */
    public static String getUserRole(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_ROLE);
    }

    /**
     * Extract user privileges from Gateway headers (comma-separated)
     */
    public static List<String> getUserPrivileges(HttpServletRequest request) {
        String privilegesHeader = request.getHeader(HEADER_USER_PRIVILEGES);
        if (privilegesHeader == null || privilegesHeader.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.asList(privilegesHeader.split(","));
    }

    /**
     * Set Spring Security authentication context from Gateway headers
     * This enables @PreAuthorize annotations to work in microservices
     */
    public static void setAuthentication(HttpServletRequest request) {
        String userId = getUserId(request);
        String email = getUserEmail(request);
        String role = getUserRole(request);
        List<String> privileges = getUserPrivileges(request);

        // Extract JWT token from Authorization header for service-to-service calls
        String jwtToken = null;
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtToken = authHeader.substring(7);
        }
        
        if (userId != null && email != null) {
            // Create authorities from role and privileges
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            
            if (role != null) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
            
            authorities.addAll(privileges.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList()));

            // Set authentication in Spring Security context with JWT token
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(userId, jwtToken, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }

    /**
     * Check if current user has a specific privilege
     */
    public static boolean hasPrivilege(HttpServletRequest request, String privilege) {
        return getUserPrivileges(request).contains(privilege);
    }

    /**
     * Get current authenticated user ID from Security Context
     * (after setAuthentication has been called)
     */
    public static String getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof String) {
            return (String) authentication.getPrincipal();
        }
        return null;
    }
}
