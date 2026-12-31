package com.portal.referralportal.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    public Map<String, Object> summary() {
        long total = auditLogRepository.count();
        List<Map<String, Object>> topActions = auditLogRepository.findTopActions(PageRequest.of(0, 5))
                .stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("action", row[0]);
                    item.put("count", row[1]);
                    return item;
                })
                .toList();
        return Map.of(
                "totalLogs", total,
                "topActions", topActions
        );
    }
}
