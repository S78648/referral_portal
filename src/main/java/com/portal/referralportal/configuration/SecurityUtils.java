package com.portal.referralportal.configuration;

import com.portal.referralportal.model.Users;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Users getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        return principal instanceof Users user ? user : null;
    }

    public static Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        try {
            if (principal instanceof Users user) {
                return user.getId();
            } else if (principal instanceof UserDetails userDetails) {
                return Long.parseLong(userDetails.getUsername());
            } else if (principal instanceof String s) {
                return Long.parseLong(s);
            }
        } catch (NumberFormatException ignored) {}
        return null;
    }

    /**
     * Returns the linked employee/recruiter record id (Users.userId), falling back to Users.id.
     */
    public static Long getLinkedProfileId() {
        Users user = getCurrentUser();
        if (user == null) return getUserId();
        return user.getUserId() != null ? user.getUserId() : user.getId();
    }

    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        String target = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(target::equalsIgnoreCase);
    }

    /**
     * Allows ADMIN and RECRUITER full access; restricts EMPLOYEE callers to their own records.
     */
    public static void assertEmployeeAccess(Long requestedEmployeeId) {
        if (hasRole("ADMIN") || hasRole("RECRUITER")) {
            return;
        }
        Long currentProfileId = getLinkedProfileId();
        if (currentProfileId == null || !currentProfileId.equals(requestedEmployeeId)) {
            throw new AccessDeniedException("You do not have permission to access another employee's records");
        }
    }

    public static String getUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return "SYSTEM";
        return auth.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse("USER");
    }

    public static String getClientIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return "UNKNOWN";
        HttpServletRequest req = attrs.getRequest();
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) return forwarded.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
