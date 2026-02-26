package cn.har01d.crm.controller;

import cn.har01d.crm.entity.EmailLog;
import cn.har01d.crm.entity.EmailTemplate;
import cn.har01d.crm.service.EmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // ==================== Send Email ====================

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmailLog> sendEmail(@RequestBody SendEmailRequest req) {
        EmailLog log = emailService.sendEmail(req.to(), req.subject(), req.body(),
                req.relatedEntityType(), req.relatedEntityId(), null);
        return ResponseEntity.ok(log);
    }

    @PostMapping("/send-with-template")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmailLog> sendWithTemplate(@RequestBody SendTemplateRequest req) {
        EmailLog log = emailService.sendWithTemplate(req.templateId(), req.to(), req.variables(),
                req.relatedEntityType(), req.relatedEntityId());
        return ResponseEntity.ok(log);
    }

    @PostMapping("/preview-template")
    public ResponseEntity<Map<String, String>> previewTemplate(@RequestBody PreviewRequest req) {
        String preview = emailService.previewTemplate(req.templateId(), req.variables());
        return ResponseEntity.ok(Map.of("preview", preview));
    }

    // ==================== Templates CRUD ====================

    @GetMapping("/templates")
    public List<EmailTemplate> listTemplates() {
        return emailService.getAllTemplates();
    }

    @GetMapping("/templates/active")
    public List<EmailTemplate> listActiveTemplates() {
        return emailService.getActiveTemplates();
    }

    @GetMapping("/templates/{id}")
    public ResponseEntity<EmailTemplate> getTemplate(@PathVariable Long id) {
        EmailTemplate t = emailService.getTemplate(id);
        return t != null ? ResponseEntity.ok(t) : ResponseEntity.notFound().build();
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public EmailTemplate createTemplate(@Valid @RequestBody EmailTemplate template) {
        template.setId(null);
        return emailService.saveTemplate(template);
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<EmailTemplate> updateTemplate(@PathVariable Long id, @Valid @RequestBody EmailTemplate template) {
        EmailTemplate existing = emailService.getTemplate(id);
        if (existing == null) return ResponseEntity.notFound().build();
        existing.setName(template.getName());
        existing.setSubject(template.getSubject());
        existing.setBody(template.getBody());
        existing.setCategory(template.getCategory());
        existing.setActive(template.isActive());
        return ResponseEntity.ok(emailService.saveTemplate(existing));
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        emailService.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== Logs ====================

    @GetMapping("/logs")
    public List<EmailLog> listLogs() {
        return emailService.getAllLogs();
    }

    @GetMapping("/logs/entity")
    public List<EmailLog> logsByEntity(@RequestParam String entityType, @RequestParam Long entityId) {
        return emailService.getLogsByEntity(entityType, entityId);
    }

    // ==================== Request Records ====================

    record SendEmailRequest(@NotBlank String to, @NotBlank String subject, @NotBlank String body,
                            String relatedEntityType, Long relatedEntityId) {}

    record SendTemplateRequest(Long templateId, @NotBlank String to, Map<String, String> variables,
                               String relatedEntityType, Long relatedEntityId) {}

    record PreviewRequest(Long templateId, Map<String, String> variables) {}
}
