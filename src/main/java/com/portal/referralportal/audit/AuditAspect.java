package com.portal.referralportal.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditRepo;
    private final AuditService auditService;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpServletRequest request;

    @Around("@annotation(com.portal.referralportal.audit.Auditable)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Auditable annotation = method.getAnnotation(Auditable.class);

        String action = annotation.action();
        String entityType = annotation.entity();

        String userId = extractUserId();
        String userRole = extractUserRole();
        String clientIp = request.getRemoteAddr();
        String requestId = MDC.get("requestId");

        Object[] args = joinPoint.getArgs();
        String beforeData = null;

        // Capture real entity snapshot before the method executes when an entity id is present
        String existingId = extractEntityIdFromArgs(args);
        if (existingId != null) {
            beforeData = auditService.loadEntitySnapshot(entityType, existingId)
                    .map(snapshot -> {
                        try {
                            return mapper.writeValueAsString(snapshot);
                        } catch (Exception e) {
                            return "{ \"id\": \"" + existingId + "\" }";
                        }
                    })
                    .orElse("{ \"id\": \"" + existingId + "\" }");
        }

        Object response;
        String afterData;
        String entityId = null;

        try {
            response = joinPoint.proceed();

            entityId = extractEntityId(response);
            afterData = mapper.writeValueAsString(response);

            saveAuditLog(userId, userRole, action, entityType, entityId,
                    beforeData, afterData, "SUCCESS", clientIp, requestId);

            return response;

        } catch (Exception ex) {

            saveAuditLog(userId, userRole, action, entityType, entityId,
                    beforeData, ex.getMessage(), "FAILED", clientIp, requestId);

            throw ex;
        }
    }

    private void saveAuditLog(
            String userId, String userRole, String action, String entityType,
            String entityId, String beforeData, String afterData,
            String description, String ipAddress, String requestId
    ) {
        AuditLog log = new AuditLog();

        log.setUserId(parseUserId(userId));
        log.setUserRole(userRole);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setBeforeData(beforeData);
        log.setAfterData(afterData);
        log.setDescription(description);
        log.setIpAddress(ipAddress);
        log.setRequestId(requestId);

        auditRepo.save(log);
    }

    private Long parseUserId(String userId) {
        try {
            return Long.parseLong(userId);
        } catch (Exception e) {
            return null;
        }
    }

    private String extractUserId() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();

            if (auth == null || auth.getPrincipal() == null)
                return "system";

            String principal = auth.getPrincipal().toString();

            if (principal.equals("anonymousUser") || principal.contains("ROLE_ANONYMOUS"))
                return "system";

            return principal;
        } catch (Exception e) {
            return "system";
        }
    }

    private String extractUserRole() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null) return "ROLE_ANONYMOUS";
            return auth.getAuthorities().toString();
        } catch (Exception e) {
            return "ROLE_ANONYMOUS";
        }
    }

    private String extractEntityId(Object response) {
        if (response == null) return null;

        try {
            var field = response.getClass().getDeclaredField("id");
            field.setAccessible(true);
            Object val = field.get(response);
            return val != null ? val.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String extractEntityIdFromArgs(Object[] args) {
        if (args == null) return null;

        for (Object arg : args) {
            try {
                var field = arg.getClass().getDeclaredField("id");
                field.setAccessible(true);
                Object val = field.get(arg);
                if (val != null) return val.toString();
            } catch (Exception ignored) {}
        }
        return null;
    }
}
