package cn.har01d.crm.service;

import cn.har01d.crm.entity.AuditLog;
import cn.har01d.crm.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(AuditLog.ActionType action, String entityType, Long entityId, String entityName, String details) {
        AuditLog log = new AuditLog();
        log.setUsername(getCurrentUsername());
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setEntityName(entityName);
        log.setDetails(details);
        log.setIpAddress(getClientIp());
        repository.save(log);
    }

    public void log(AuditLog.ActionType action, String entityType, Long entityId, String entityName) {
        log(action, entityType, entityId, entityName, null);
    }

    public void logLogin(String username, String ip) {
        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setAction(AuditLog.ActionType.LOGIN);
        log.setEntityType("user");
        log.setDetails("User logged in");
        log.setIpAddress(ip);
        repository.save(log);
    }

    public List<AuditLog> getAll() {
        return repository.findTop200ByOrderByCreatedAtDesc();
    }

    public List<AuditLog> getByUsername(String username) {
        return repository.findByUsernameOrderByCreatedAtDesc(username);
    }

    public List<AuditLog> getByEntityType(String entityType) {
        return repository.findByEntityTypeOrderByCreatedAtDesc(entityType);
    }

    public List<AuditLog> getByAction(AuditLog.ActionType action) {
        return repository.findByActionOrderByCreatedAtDesc(action);
    }

    public List<AuditLog> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return repository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserDetails ud) {
            return ud.getUsername();
        }
        return "system";
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String xff = request.getHeader("X-Forwarded-For");
                if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
                return request.getRemoteAddr();
            }
        } catch (Exception ignored) {}
        return null;
    }
}
