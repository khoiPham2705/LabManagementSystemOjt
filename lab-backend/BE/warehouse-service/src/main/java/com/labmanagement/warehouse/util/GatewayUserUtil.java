package com.labmanagement.warehouse.util;

import java.util.Arrays;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Utility class to extract user information from API Gateway headers
 * Gateway adds these headers after JWT validation: X-User-ID, X-User-Email, X-User-Role, X-User-Privileges
 */
public class GatewayUserUtil {
    
    private static final String HEADER_USER_ID = "X-User-ID";
    private static final String HEADER_USER_EMAIL = "X-User-Email";
    private static final String HEADER_USER_ROLE = "X-User-Role";
    private static final String HEADER_USER_PRIVILEGES = "X-User-Privileges";
    
    /**
     * Get user ID from Gateway headers
     */
    public static String getUserId(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_ID);
    }
    
    /**
     * Get user email from Gateway headers
     */
    public static String getUserEmail(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_EMAIL);
    }
    
    /**
     * Get user role from Gateway headers
     */
    public static String getUserRole(HttpServletRequest request) {
        return request.getHeader(HEADER_USER_ROLE);
    }
    
    /**
     * Get user privileges from Gateway headers (comma-separated)
     */
    public static List<String> getUserPrivileges(HttpServletRequest request) {
        String privileges = request.getHeader(HEADER_USER_PRIVILEGES);
        if (privileges == null || privileges.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(privileges.split(","));
    }
    
    /**
     * Set Spring Security authentication from Gateway headers
     * This allows @PreAuthorize annotations to work
     */
    public static void setAuthentication(HttpServletRequest request) {
        String userId = getUserId(request);
        String email = getUserEmail(request);
        List<String> privileges = getUserPrivileges(request);
        
        // Extract JWT token from Authorization header for service-to-service calls
        String jwtToken = null;
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtToken = authHeader.substring(7);
        }
        
        if (userId != null && email != null) {
            List<SimpleGrantedAuthority> authorities = privileges.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();
            
            // Pass JWT token as credentials for downstream service calls
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    userId, jwtToken, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }
    
    /**
     * Check if user has specific privilege
     */
    public static boolean hasPrivilege(HttpServletRequest request, String privilege) {
        List<String> privileges = getUserPrivileges(request);
        return privileges.contains(privilege);
    }
    
    /**
     * Get current authenticated user ID from Security Context
     */
    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }
}
