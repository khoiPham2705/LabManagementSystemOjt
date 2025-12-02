package com.labmanagement.testorder.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GatewayAuthenticationFilterTest {

    private final GatewayAuthenticationFilter filter = new GatewayAuthenticationFilter();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void skipsSwaggerAndActuatorPaths() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI("/swagger-ui/index.html");
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, resp, (jakarta.servlet.FilterChain) chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void parsesJwtFromAuthorizationAndSetsAuthentication() throws Exception {
        // use same secret as implementation
        String secret = "supersecret_key_for_jwt_token_generation_must_be_at_least_256_bits";

        String token = Jwts.builder()
                .setSubject("svc-user")
                .claim("privileges", List.of("A1","B2"))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI("/api/do-something");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, resp, (jakarta.servlet.FilterChain) chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("svc-user", auth.getPrincipal());
        assertEquals(token, auth.getCredentials());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("A1")));
    }

    @Test
    void usesGatewayHeadersAndCookieToken() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI("/v1/resource");
        req.addHeader("X-User-ID", "h-user");
        req.addHeader("X-User-Email", "me@example.com");
        req.addHeader("X-User-Privileges", "P1,P2");
        // cookie-based token should be picked up
        req.setCookies(new Cookie("jwt", "cookie-token-1"));

        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, resp, (jakarta.servlet.FilterChain) chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("h-user", auth.getPrincipal());
        assertEquals("cookie-token-1", auth.getCredentials());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("P1")));
    }
}
