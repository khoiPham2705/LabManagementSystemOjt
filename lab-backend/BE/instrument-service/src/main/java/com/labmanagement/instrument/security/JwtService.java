// package com.labmanagement.instrument.security;

// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.Jwts;
// import io.jsonwebtoken.security.Keys;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.stereotype.Service;

// import javax.crypto.SecretKey;
// import java.util.Date;
// import java.util.List;
// import java.util.function.Function;

// @Service
// @Slf4j
// public class JwtService {

//     @Value("${jwt.secret}")
//     private String secret;

//     public String extractUsername(String token) {
//         return extractClaim(token, Claims::getSubject);
//     }

//     public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
//         final Claims claims = extractAllClaims(token);
//         return claimsResolver.apply(claims);
//     }

//     @SuppressWarnings("unchecked")
//     public List<String> extractPrivileges(String token) {
//         try {
//             Claims claims = extractAllClaims(token);
//             Object privilegesObj = claims.get("privileges");
//             if (privilegesObj instanceof List<?>) {
//                 return (List<String>) privilegesObj;
//             }
//             return List.of();
//         } catch (Exception e) {
//             log.error("Error extracting privileges from token: {}", e.getMessage());
//             return List.of();
//         }
//     }

//     public String extractRole(String token) {
//         try {
//             Claims claims = extractAllClaims(token);
//             return claims.get("role", String.class);
//         } catch (Exception e) {
//             log.error("Error extracting role from token: {}", e.getMessage());
//             return null;
//         }
//     }

//     public boolean isTokenValid(String token) {
//         try {
//             extractAllClaims(token);
//             return !isTokenExpired(token);
//         } catch (Exception e) {
//             log.error("JWT validation error: {}", e.getMessage());
//             return false;
//         }
//     }

//     private Claims extractAllClaims(String token) {
//         return Jwts.parserBuilder()
//                 .setSigningKey(getSigningKey())
//                 .build()
//                 .parseClaimsJws(token)
//                 .getBody();
//     }

//     private boolean isTokenExpired(String token) {
//         return extractExpiration(token).before(new Date());
//     }

//     private Date extractExpiration(String token) {
//         return extractClaim(token, Claims::getExpiration);
//     }

//     private SecretKey getSigningKey() {
//         return Keys.hmacShaKeyFor(secret.getBytes());
//     }
// }
