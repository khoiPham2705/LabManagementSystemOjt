package com.labmanagement.testorder.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GatewayUserUtilTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getHeaderValuesAndPrivileges() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-User-ID", "u-1");
        req.addHeader("X-User-Email", "a@b.com");
        req.addHeader("X-User-Role", "ADMIN");
        req.addHeader("X-User-Privileges", "P1,P2");

        assertEquals("u-1", GatewayUserUtil.getUserId(req));
        assertEquals("a@b.com", GatewayUserUtil.getUserEmail(req));
        assertEquals("ADMIN", GatewayUserUtil.getUserRole(req));

        List<String> privs = GatewayUserUtil.getUserPrivileges(req);
        assertTrue(privs.contains("P1"));
        assertTrue(privs.contains("P2"));

        // hasPrivilege
        assertTrue(GatewayUserUtil.hasPrivilege(req, "P1"));
        assertFalse(GatewayUserUtil.hasPrivilege(req, "UNKNOWN"));
    }

    @Test
    void setAuthenticationAndGetCurrentUserIdWithBearer() {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-User-ID", "u-123");
        req.addHeader("X-User-Email", "me@example.com");
        req.addHeader("X-User-Role", "USER");
        req.addHeader("X-User-Privileges", "A,B");
        req.addHeader("Authorization", "Bearer token-stub");

        GatewayUserUtil.setAuthentication(req);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("u-123", auth.getPrincipal());
        assertEquals("token-stub", auth.getCredentials());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void getCurrentUserIdWhenNotStringPrincipal() {
        // set a non string principal
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(12345, null)
        );

        assertNull(GatewayUserUtil.getCurrentUserId());
    }
}
