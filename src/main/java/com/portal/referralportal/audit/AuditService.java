package com.portal.referralportal.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portal.referralportal.configuration.SecurityUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repo;
    private final ObjectMapper objectMapper;
    private final EntityManager em;

    @Transactional
    public void log(String action,
                    Object before,
                    Object after,
                    String entityType,
                    String entityId,
                    String description) {

        AuditLog entry = AuditLog.builder()
                .timestamp(LocalDateTime.now())
                .userId(SecurityUtils.getUserId())
                .userRole(SecurityUtils.getUserRole())
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .beforeData(toJson(before))
                .afterData(toJson(after))
                .description(description)
                .ipAddress(SecurityUtils.getClientIp())
                .requestId(MDC.get("requestId"))
                .build();

        repo.save(entry);
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return "{\"error\":\"unable_to_serialize\"}";
        }
    }

    /**
     * Attempts to load an entity by class name + id using EntityManager.
     * entityClassName should be fully qualified OR simple name — this method tries both.
     */
    public Optional<Object> loadEntitySnapshot(String entityType, String entityId) {
        if (entityId == null) return Optional.empty();
        try {
            // attempt to find entity by scanning managed entities by simple name
            // Try fully qualified name first
            Class<?> clazz;
            try {
                clazz = Class.forName(entityType);
            } catch (ClassNotFoundException e) {
                // try scanning by simpleName across persistence unit — simpler approach: assume package base
                // replace 'com.portal.referralportal' with your root package if needed
                String fqcn = "com.portal.referralportal.model." + entityType;
                clazz = Class.forName(fqcn);
            }
            Object id = parseIdValue(entityId, clazz);
            Object found = em.find(clazz, id);
            return Optional.ofNullable(found);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private Object parseIdValue(String idStr, Class<?> clazz) {
        // best-effort: try Long then String
        try { return Long.valueOf(idStr); } catch (NumberFormatException ignored) {}
        return idStr;
    }
}
