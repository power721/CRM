package cn.har01d.crm.service;

import cn.har01d.crm.entity.EmailLog;
import cn.har01d.crm.entity.EmailTemplate;
import cn.har01d.crm.repository.EmailLogRepository;
import cn.har01d.crm.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateRepository templateRepository;
    private final EmailLogRepository logRepository;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:noreply@crm.com}")
    private String mailFrom;

    public EmailService(JavaMailSender mailSender,
                        EmailTemplateRepository templateRepository,
                        EmailLogRepository logRepository) {
        this.mailSender = mailSender;
        this.templateRepository = templateRepository;
        this.logRepository = logRepository;
    }

    public EmailLog sendEmail(String to, String subject, String body,
                              String relatedEntityType, Long relatedEntityId, String templateName) {
        EmailLog log = new EmailLog();
        log.setToAddress(to);
        log.setSubject(subject);
        log.setBody(body);
        log.setDirection(EmailLog.EmailDirection.OUTBOUND);
        log.setRelatedEntityType(relatedEntityType);
        log.setRelatedEntityId(relatedEntityId);
        log.setTemplateName(templateName);

        if (mailEnabled) {
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom(mailFrom);
                msg.setTo(to);
                msg.setSubject(subject);
                msg.setText(body);
                mailSender.send(msg);
                log.setStatus(EmailLog.EmailStatus.SENT);
            } catch (Exception e) {
                log.setStatus(EmailLog.EmailStatus.FAILED);
                log.setErrorMessage(e.getMessage());
            }
        } else {
            log.setStatus(EmailLog.EmailStatus.SENT);
        }

        return logRepository.save(log);
    }

    public EmailLog sendWithTemplate(Long templateId, String to, Map<String, String> variables,
                                     String relatedEntityType, Long relatedEntityId) {
        EmailTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        String subject = replaceVariables(template.getSubject(), variables);
        String body = replaceVariables(template.getBody(), variables);

        return sendEmail(to, subject, body, relatedEntityType, relatedEntityId, template.getName());
    }

    public String replaceVariables(String text, Map<String, String> variables) {
        if (text == null || variables == null) return text;
        String result = text;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }

    public String previewTemplate(Long templateId, Map<String, String> variables) {
        EmailTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        return replaceVariables(template.getBody(), variables);
    }

    // Template CRUD
    public List<EmailTemplate> getAllTemplates() { return templateRepository.findAll(); }
    public List<EmailTemplate> getActiveTemplates() { return templateRepository.findByActiveTrue(); }
    public EmailTemplate getTemplate(Long id) { return templateRepository.findById(id).orElse(null); }
    public EmailTemplate saveTemplate(EmailTemplate template) { return templateRepository.save(template); }
    public void deleteTemplate(Long id) { templateRepository.deleteById(id); }

    // Logs
    public List<EmailLog> getAllLogs() { return logRepository.findAllByOrderBySentAtDesc(); }
    public List<EmailLog> getLogsByEntity(String entityType, Long entityId) {
        return logRepository.findByRelatedEntityTypeAndRelatedEntityIdOrderBySentAtDesc(entityType, entityId);
    }
}
