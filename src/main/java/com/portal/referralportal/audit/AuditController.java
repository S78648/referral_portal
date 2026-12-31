package com.portal.referralportal.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public Page<AuditLog> getLogs(@RequestParam(required = false) Long userId,
                                  @RequestParam(required = false) String action,
                                  Pageable pageable) {

        if (userId != null) return auditLogRepository.findByUserId(userId, pageable);
        if (action != null && !action.isBlank()) return auditLogRepository.findByActionContainingIgnoreCase(action, pageable);
        return auditLogRepository.findAll(pageable);
    }

    @GetMapping("/entity")
    public Page<AuditLog> getByEntity(@RequestParam String type, @RequestParam String id, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityId(type, id, pageable);
    }

    @GetMapping("/dashboard/summary")
    public Object summary() {
        // simple summary: top 5 actions (DB optimized query would be better)
        long total = auditLogRepository.count();
        return java.util.Map.of(
                "totalLogs", total
        );
    }
}
