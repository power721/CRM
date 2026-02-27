package cn.har01d.crm.controller;

import cn.har01d.crm.entity.WorkflowInstance;
import cn.har01d.crm.entity.WorkflowTemplate;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.repository.WorkflowInstanceRepository;
import cn.har01d.crm.repository.WorkflowTemplateRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/workflow-automation")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class WorkflowAutomationController {

    private final WorkflowTemplateRepository templateRepo;
    private final WorkflowInstanceRepository instanceRepo;
    private final UserRepository userRepository;

    public WorkflowAutomationController(WorkflowTemplateRepository templateRepo,
                                         WorkflowInstanceRepository instanceRepo,
                                         UserRepository userRepository) {
        this.templateRepo = templateRepo;
        this.instanceRepo = instanceRepo;
        this.userRepository = userRepository;
    }

    // ==================== Templates ====================

    @GetMapping("/templates")
    public List<Map<String, Object>> listTemplates(@RequestParam(required = false) String scope,
                                                     @RequestParam(required = false) String trigger) {
        List<WorkflowTemplate> list;
        if (scope != null && trigger != null) {
            list = templateRepo.findByEntityScopeAndTriggerTypeAndEnabled(
                    WorkflowTemplate.EntityScope.valueOf(scope),
                    WorkflowTemplate.TriggerType.valueOf(trigger), true);
        } else if (scope != null) {
            list = templateRepo.findByEntityScope(WorkflowTemplate.EntityScope.valueOf(scope));
        } else {
            list = templateRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        return list.stream().map(this::templateToMap).toList();
    }

    @GetMapping("/templates/{id}")
    public ResponseEntity<Map<String, Object>> getTemplate(@PathVariable Long id) {
        return templateRepo.findById(id).map(t -> ResponseEntity.ok(templateToMap(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/templates")
    public Map<String, Object> createTemplate(@Valid @RequestBody Map<String, Object> body) {
        WorkflowTemplate t = new WorkflowTemplate();
        applyTemplateFields(t, body);
        return templateToMap(templateRepo.save(t));
    }

    @PutMapping("/templates/{id}")
    public ResponseEntity<Map<String, Object>> updateTemplate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return templateRepo.findById(id).map(t -> {
            applyTemplateFields(t, body);
            return ResponseEntity.ok(templateToMap(templateRepo.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/templates/{id}/toggle")
    public ResponseEntity<Map<String, Object>> toggleTemplate(@PathVariable Long id) {
        return templateRepo.findById(id).map(t -> {
            t.setEnabled(!t.isEnabled());
            return ResponseEntity.ok(templateToMap(templateRepo.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        if (templateRepo.existsById(id)) { templateRepo.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    // ==================== Instances ====================

    @GetMapping("/instances")
    public Page<Map<String, Object>> listInstances(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long templateId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<WorkflowInstance> result;
        if (status != null) result = instanceRepo.findByStatus(WorkflowInstance.InstanceStatus.valueOf(status), pr);
        else if (templateId != null) result = instanceRepo.findByTemplateId(templateId, pr);
        else result = instanceRepo.findAll(pr);
        return result.map(this::instanceToMap);
    }

    @PostMapping("/instances/{templateId}/run")
    public Map<String, Object> runWorkflow(@PathVariable Long templateId, @RequestBody Map<String, Object> body) {
        WorkflowTemplate t = templateRepo.findById(templateId).orElseThrow();
        WorkflowInstance inst = new WorkflowInstance();
        inst.setTemplate(t);
        inst.setEntityType((String) body.get("entityType"));
        inst.setEntityId(body.get("entityId") != null ? ((Number) body.get("entityId")).longValue() : null);
        inst.setEntityName((String) body.get("entityName"));
        inst.setTotalSteps(1);
        inst.setCurrentStep(1);
        inst.setStatus(WorkflowInstance.InstanceStatus.COMPLETED);
        inst.setCompletedAt(LocalDateTime.now());
        inst.setExecutionLog("[{\"step\":1,\"action\":\"executed\",\"time\":\"" + LocalDateTime.now() + "\"}]");
        t.setExecutionCount(t.getExecutionCount() + 1);
        templateRepo.save(t);
        return instanceToMap(instanceRepo.save(inst));
    }

    @PutMapping("/instances/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelInstance(@PathVariable Long id) {
        return instanceRepo.findById(id).map(inst -> {
            inst.setStatus(WorkflowInstance.InstanceStatus.CANCELLED);
            return ResponseEntity.ok(instanceToMap(instanceRepo.save(inst)));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ==================== Stats ====================

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
                "totalTemplates", templateRepo.count(),
                "activeTemplates", templateRepo.findByEnabled(true).size(),
                "totalInstances", instanceRepo.count(),
                "running", instanceRepo.countByStatus(WorkflowInstance.InstanceStatus.RUNNING),
                "completed", instanceRepo.countByStatus(WorkflowInstance.InstanceStatus.COMPLETED),
                "failed", instanceRepo.countByStatus(WorkflowInstance.InstanceStatus.FAILED)
        );
    }

    // ==================== Helpers ====================

    private void applyTemplateFields(WorkflowTemplate t, Map<String, Object> body) {
        if (body.containsKey("name")) t.setName((String) body.get("name"));
        if (body.containsKey("description")) t.setDescription((String) body.get("description"));
        if (body.containsKey("triggerType")) t.setTriggerType(WorkflowTemplate.TriggerType.valueOf((String) body.get("triggerType")));
        if (body.containsKey("entityScope")) t.setEntityScope(WorkflowTemplate.EntityScope.valueOf((String) body.get("entityScope")));
        if (body.containsKey("triggerCondition")) t.setTriggerCondition((String) body.get("triggerCondition"));
        if (body.containsKey("actions")) t.setActions((String) body.get("actions"));
        if (body.containsKey("enabled")) t.setEnabled((Boolean) body.get("enabled"));
        if (body.containsKey("createdById")) userRepository.findById(((Number) body.get("createdById")).longValue()).ifPresent(t::setCreatedBy);
    }

    private Map<String, Object> templateToMap(WorkflowTemplate t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId()); m.put("name", t.getName()); m.put("description", t.getDescription());
        m.put("triggerType", t.getTriggerType()); m.put("entityScope", t.getEntityScope());
        m.put("triggerCondition", t.getTriggerCondition()); m.put("actions", t.getActions());
        m.put("enabled", t.isEnabled()); m.put("executionCount", t.getExecutionCount());
        m.put("createdBy", t.getCreatedBy() != null ? Map.of("id", t.getCreatedBy().getId(), "displayName", t.getCreatedBy().getDisplayName()) : null);
        m.put("createdAt", t.getCreatedAt()); m.put("updatedAt", t.getUpdatedAt());
        return m;
    }

    private Map<String, Object> instanceToMap(WorkflowInstance i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId()); m.put("templateName", i.getTemplate() != null ? i.getTemplate().getName() : null);
        m.put("templateId", i.getTemplate() != null ? i.getTemplate().getId() : null);
        m.put("status", i.getStatus()); m.put("entityType", i.getEntityType());
        m.put("entityId", i.getEntityId()); m.put("entityName", i.getEntityName());
        m.put("currentStep", i.getCurrentStep()); m.put("totalSteps", i.getTotalSteps());
        m.put("executionLog", i.getExecutionLog()); m.put("error", i.getError());
        m.put("startedAt", i.getStartedAt()); m.put("completedAt", i.getCompletedAt());
        return m;
    }
}
