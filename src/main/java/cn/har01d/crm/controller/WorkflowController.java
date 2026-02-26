package cn.har01d.crm.controller;

import cn.har01d.crm.dto.WorkflowRuleDTO;
import cn.har01d.crm.entity.WorkflowRule;
import cn.har01d.crm.repository.WorkflowRuleRepository;
import cn.har01d.crm.vo.WorkflowRuleVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class WorkflowController {

    private final WorkflowRuleRepository repository;

    public WorkflowController(WorkflowRuleRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<WorkflowRuleVO> list() {
        return repository.findAll().stream().map(WorkflowRuleVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkflowRuleVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(r -> ResponseEntity.ok(WorkflowRuleVO.from(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public WorkflowRuleVO create(@Valid @RequestBody WorkflowRuleDTO dto) {
        WorkflowRule rule = new WorkflowRule();
        rule.setName(dto.name());
        rule.setDescription(dto.description());
        rule.setTriggerType(dto.triggerType());
        rule.setConditionConfig(dto.conditionConfig());
        rule.setActionType(dto.actionType());
        rule.setActionConfig(dto.actionConfig());
        rule.setEnabled(dto.enabled());
        return WorkflowRuleVO.from(repository.save(rule));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkflowRuleVO> update(@PathVariable Long id, @Valid @RequestBody WorkflowRuleDTO dto) {
        return repository.findById(id).map(rule -> {
            rule.setName(dto.name());
            rule.setDescription(dto.description());
            rule.setTriggerType(dto.triggerType());
            rule.setConditionConfig(dto.conditionConfig());
            rule.setActionType(dto.actionType());
            rule.setActionConfig(dto.actionConfig());
            rule.setEnabled(dto.enabled());
            return ResponseEntity.ok(WorkflowRuleVO.from(repository.save(rule)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkflowRuleVO> toggle(@PathVariable Long id) {
        return repository.findById(id).map(rule -> {
            rule.setEnabled(!rule.isEnabled());
            return ResponseEntity.ok(WorkflowRuleVO.from(repository.save(rule)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
