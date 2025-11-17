// package com.labmanagement.instrument.security;

// import java.io.IOException;
// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.lang.NonNull;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.Cookie;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;

// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter {

//     @Autowired
//     private JwtService jwtService;

//     @Value("${jwt.cookie-name:token}")
//     private String cookieName;

//     @Override
//     protected void doFilterInternal(@NonNull HttpServletRequest request,
//                                     @NonNull HttpServletResponse response,
//                                     @NonNull FilterChain filterChain)
//             throws ServletException, IOException {

//         String jwt = null;

//         // Try to get JWT from Authorization header first

//         // If not in header, try to get from cookie
//         if (jwt == null) {
//             Cookie[] cookies = request.getCookies();
//             if (cookies != null) {
//                 for (Cookie cookie : cookies) {
//                     if (cookieName.equals(cookie.getName())) {
//                         jwt = cookie.getValue();
//                         break;
//                     }
//                 }
//             }
//         }

//         // If no token found, continue without authentication
//         if (jwt == null) {
//             filterChain.doFilter(request, response);
//             return;
//         }

//         String username = jwtService.extractUsername(jwt);

//         if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
//             if (jwtService.isTokenValid(jwt)) {
//                 // Extract privileges from JWT token
//                 List<String> privileges = jwtService.extractPrivileges(jwt);
//                 List<SimpleGrantedAuthority> authorities = privileges.stream()
//                         .map(SimpleGrantedAuthority::new)
//                         .collect(Collectors.toList());

//                 UsernamePasswordAuthenticationToken authToken =
//                         new UsernamePasswordAuthenticationToken(username, jwt, authorities);
//                 authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                 SecurityContextHolder.getContext().setAuthentication(authToken);
//             }
//         }

//         filterChain.doFilter(request, response);
//     }
// }
