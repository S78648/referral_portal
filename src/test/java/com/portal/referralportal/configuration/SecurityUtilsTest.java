package com.portal.referralportal.configuration;

import com.portal.referralportal.model.Users;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecurityUtilsTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(Long id, Long userId, String role) {
        Users user = new Users();
        user.setId(id);
        user.setUserId(userId);
        user.setRole(role);
        user.setEmail("user@portal.local");

        var auth = new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void getUserIdAndLinkedProfileId_readUsersPrincipal() {
        authenticate(10L, 42L, "EMPLOYEE");

        assertEquals(10L, SecurityUtils.getUserId());
        assertEquals(42L, SecurityUtils.getLinkedProfileId());
        assertEquals("ROLE_EMPLOYEE", SecurityUtils.getUserRole());
    }

    @Test
    void assertEmployeeAccess_allowsOwnRecordForEmployee() {
        authenticate(10L, 42L, "EMPLOYEE");
        assertDoesNotThrow(() -> SecurityUtils.assertEmployeeAccess(42L));
    }

    @Test
    void assertEmployeeAccess_deniesOtherEmployeeRecord() {
        authenticate(10L, 42L, "EMPLOYEE");
        assertThrows(AccessDeniedException.class, () -> SecurityUtils.assertEmployeeAccess(99L));
    }

    @Test
    void assertEmployeeAccess_allowsRecruiterAndAdminForAnyRecord() {
        authenticate(2L, 7L, "RECRUITER");
        assertDoesNotThrow(() -> SecurityUtils.assertEmployeeAccess(99L));

        authenticate(1L, 1L, "ADMIN");
        assertDoesNotThrow(() -> SecurityUtils.assertEmployeeAccess(99L));
    }
}
