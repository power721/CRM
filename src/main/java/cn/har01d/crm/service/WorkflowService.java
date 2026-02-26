package cn.har01d.crm.service;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class WorkflowService {

    private static final Logger log = LoggerFactory.getLogger(WorkflowService.class);

    private final WorkflowRuleRepository ruleRepository;
    private final NotificationService notificationService;
    private final ActivityRepository activityRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public WorkflowService(WorkflowRuleRepository ruleRepository,
                           NotificationService notificationService,
                           ActivityRepository activityRepository,
                           CustomerRepository customerRepository,
                           UserRepository userRepository,
                           ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.notificationService = notificationService;
        this.activityRepository = activityRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    public void fireTrigger(WorkflowRule.TriggerType triggerType, Map<String, Object> context) {
        List<WorkflowRule> rules = ruleRepository.findByTriggerTypeAndEnabledTrue(triggerType);
        for (WorkflowRule rule : rules) {
            try {
                if (evaluateCondition(rule, context)) {
                    executeAction(rule, context);
                    log.info("Workflow rule '{}' executed for trigger {}", rule.getName(), triggerType);
                }
            } catch (Exception e) {
                log.error("Failed to execute workflow rule '{}': {}", rule.getName(), e.getMessage());
            }
        }
    }

    private boolean evaluateCondition(WorkflowRule rule, Map<String, Object> context) {
        String config = rule.getConditionConfig();
        if (config == null || config.isBlank()) {
            return true;
        }
        try {
            Map<String, String> condition = objectMapper.readValue(config, new TypeReference<>() {});
            String field = condition.get("field");
            String operator = condition.get("operator");
            String value = condition.get("value");
            if (field == null || operator == null || value == null) return true;

            Object actual = context.get(field);
            if (actual == null) return false;

            String actualStr = actual.toString();
            return switch (operator) {
                case "equals" -> actualStr.equals(value);
                case "not_equals" -> !actualStr.equals(value);
                case "contains" -> actualStr.contains(value);
                default -> true;
            };
        } catch (Exception e) {
            log.warn("Failed to evaluate condition for rule '{}': {}", rule.getName(), e.getMessage());
            return true;
        }
    }

    private void executeAction(WorkflowRule rule, Map<String, Object> context) {
        Map<String, String> actionCfg = parseConfig(rule.getActionConfig());
        switch (rule.getActionType()) {
            case SEND_NOTIFICATION -> executeSendNotification(actionCfg, context);
            case ASSIGN_TO_USER -> executeAssignToUser(actionCfg, context);
            case CREATE_ACTIVITY -> executeCreateActivity(actionCfg, context);
            case CHANGE_STATUS -> executeChangeStatus(actionCfg, context);
            case SEND_EMAIL -> executeSendEmail(actionCfg, context);
        }
    }

    private void executeSendNotification(Map<String, String> config, Map<String, Object> context) {
        String title = resolveTemplate(config.getOrDefault("title", "Workflow Notification"), context);
        String message = resolveTemplate(config.getOrDefault("message", ""), context);
        String target = config.getOrDefault("target", "all_managers");

        if ("all".equals(target)) {
            notificationService.notifyAll(Notification.NotificationType.SYSTEM,
                    title, message, config.getOrDefault("link", ""));
        } else {
            notificationService.notifyAllManagers(Notification.NotificationType.SYSTEM,
                    title, message, config.getOrDefault("link", ""));
        }
    }

    private void executeAssignToUser(Map<String, String> config, Map<String, Object> context) {
        String username = config.get("username");
        if (username == null) return;

        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return;

        String entityType = (String) context.getOrDefault("entityType", "");
        Long entityId = context.get("entityId") != null ? ((Number) context.get("entityId")).longValue() : null;
        if (entityId == null) return;

        String title = "Assigned: " + context.getOrDefault("entityName", entityType + " #" + entityId);
        notificationService.createNotification(user, Notification.NotificationType.SYSTEM,
                title, "You have been assigned to " + entityType + " '" + context.getOrDefault("entityName", "") + "'",
                "/" + entityType + "s");
    }

    private void executeCreateActivity(Map<String, String> config, Map<String, Object> context) {
        Activity activity = new Activity();
        activity.setSubject(resolveTemplate(config.getOrDefault("subject", "Follow-up Task"), context));
        activity.setType(Activity.ActivityType.valueOf(config.getOrDefault("type", "TASK")));
        activity.setDescription(resolveTemplate(config.getOrDefault("description", ""), context));

        int dueDays = Integer.parseInt(config.getOrDefault("dueDays", "3"));
        activity.setDueDate(LocalDateTime.now().plusDays(dueDays));

        Long customerId = context.get("customerId") != null ? ((Number) context.get("customerId")).longValue() : null;
        if (customerId != null) {
            customerRepository.findById(customerId).ifPresent(activity::setCustomer);
        }

        activityRepository.save(activity);
        log.info("Workflow created activity: {}", activity.getSubject());
    }

    private void executeChangeStatus(Map<String, String> config, Map<String, Object> context) {
        String newStatus = config.get("newStatus");
        Long customerId = context.get("customerId") != null ? ((Number) context.get("customerId")).longValue() : null;
        if (newStatus == null || customerId == null) return;

        customerRepository.findById(customerId).ifPresent(customer -> {
            try {
                customer.setStatus(Customer.CustomerStatus.valueOf(newStatus));
                customerRepository.save(customer);
                log.info("Workflow changed customer {} status to {}", customer.getName(), newStatus);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status: {}", newStatus);
            }
        });
    }

    private void executeSendEmail(Map<String, String> config, Map<String, Object> context) {
        log.info("Workflow email action triggered (title={}). Email sending requires mail config.",
                resolveTemplate(config.getOrDefault("title", ""), context));
    }

    private String resolveTemplate(String template, Map<String, Object> context) {
        String result = template;
        for (Map.Entry<String, Object> entry : context.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}", String.valueOf(entry.getValue()));
        }
        return result;
    }

    private Map<String, String> parseConfig(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }
}
