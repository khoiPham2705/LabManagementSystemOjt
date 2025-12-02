package com.example.iam.security;

import com.example.iam.model.User;
import com.example.iam.repository.UserRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.PrivilegeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final ObjectMapper objectMapper;
    
    @Value("${jwt.cookie-name}")
    private String cookieName;
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Skip authentication for public endpoints
        if (isPublicEndpoint(path)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            String token = extractTokenFromRequest(request);
            
            // No token found - return 401 Unauthenticated
            if (token == null) {
                sendUnauthenticatedResponse(response, "No authentication token provided");
                return;
            }
            
            // Validate token
            if (!jwtService.isTokenValid(token)) {
                sendUnauthenticatedResponse(response, "Invalid or expired token");
                return;
            }
            
            // Extract user and set authentication
            String userId = jwtService.extractUserId(token);
            User user = userRepository.findById(userId).orElse(null);
            
            if (user == null) {
                sendUnauthenticatedResponse(response, "User not found");
                return;
            }
            
            if (!Boolean.TRUE.equals(user.getIsActive())) {
                sendUnauthenticatedResponse(response, "User account is inactive");
                return;
            }
            
            // Load authorities and set authentication
            var authorities = loadUserAuthorities(userId, user.getRoleId());
            
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userId, null, authorities
            );
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
            
            log.info(" User {} authenticated | Authorities: {}", userId, authorities.size());
            
        } catch (Exception e) {
            log.error("Authentication error: {}", e.getMessage());
            sendUnauthenticatedResponse(response, "Authentication failed: " + e.getMessage());
            return;
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * Check if the endpoint is public (no authentication required)
     */
    private boolean isPublicEndpoint(String path) {
        return path.startsWith("/api/auth/login") || 
               path.startsWith("/api/auth/logout") ||
               path.startsWith("/api/auth/register") ||
               path.startsWith("/api/auth/verify") ||           // Added: Email verification
               path.startsWith("/api/auth/verify-otp") ||
               path.startsWith("/api/auth/resend-otp") ||
               path.startsWith("/api/auth/create-user") ||
               path.startsWith("/api/auth/forgot-password") ||
               path.startsWith("/api/auth/reset-password") ||   // Added: Reset password
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/actuator") ||                  // Added: Actuator endpoints
               path.startsWith("/api-docs");
    }
    
    /**
     * Send 401 Unauthorized response with JSON body
     */
    private void sendUnauthenticatedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 401);
        errorResponse.put("message", "Unauthenticated");
        errorResponse.put("error", message);
        
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
    
    /**
     * Load user authorities from role privileges
     */
    private ArrayList<SimpleGrantedAuthority> loadUserAuthorities(String userId, String roleId) {
        var authorities = new ArrayList<SimpleGrantedAuthority>();
        
        if (roleId == null) {
            log.warn("User {} has no role assigned", userId);
            return authorities;
        }
        
        try {
            var role = roleRepository.findById(roleId).orElse(null);
            if (role == null) {
                log.warn("Role {} not found for user {}", roleId, userId);
                return authorities;
            }
            
            log.debug("User {} → Role: {} ({})", userId, role.getRoleName(), role.getRoleCode());
            
            if (role.getPrivilegeIds() == null || role.getPrivilegeIds().isEmpty()) {
                log.warn("Role {} has NO privileges!", role.getRoleName());
                return authorities;
            }
            
            // Convert ObjectId to String for repository query
            List<String> privilegeIdStrings = role.getPrivilegeIds().stream()
                    .map(ObjectId::toHexString)
                    .collect(Collectors.toList());
            
            var privileges = privilegeRepository.findAllById(privilegeIdStrings);
            
            for (var privilege : privileges) {
                String code = privilege.getPrivilegeCode();
                if (code == null || code.isEmpty()) {
                    code = privilege.getPrivilegeName();
                }
                if (code != null && !code.isEmpty()) {
                    authorities.add(new SimpleGrantedAuthority(code));
                }
            }
            
            log.info(" User {} | Role: {} | Authorities: {}", userId, role.getRoleName(), authorities.size());
            
        } catch (Exception ex) {
            log.error("Failed to load privileges for user {}: {}", userId, ex.getMessage(), ex);
        }
        
        return authorities;
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        // Try to get from Authorization header
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        // Try to get from cookie
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        
        return null;
    }
}