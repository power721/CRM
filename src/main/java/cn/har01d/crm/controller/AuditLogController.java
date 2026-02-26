package cn.har01d.crm.controller;

import cn.har01d.crm.entity.AuditLog;
import cn.har01d.crm.service.AuditLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public List<AuditLog> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) AuditLog.ActionType action,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        if (username != null && !username.isBlank()) {
            return auditLogService.getByUsername(username);
        }
        if (entityType != null && !entityType.isBlank()) {
            return auditLogService.getByEntityType(entityType);
        }
        if (action != null) {
            return auditLogService.getByAction(action);
        }
        if (start != null && end != null) {
            return auditLogService.getByDateRange(LocalDateTime.parse(start), LocalDateTime.parse(end));
        }
        return auditLogService.getAll();
    }
}
