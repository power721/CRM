package cn.har01d.crm.repository;

import cn.har01d.crm.entity.WorkflowTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowTemplateRepository extends JpaRepository<WorkflowTemplate, Long> {
    List<WorkflowTemplate> findByEnabled(boolean enabled);
    List<WorkflowTemplate> findByEntityScope(WorkflowTemplate.EntityScope scope);
    List<WorkflowTemplate> findByTriggerType(WorkflowTemplate.TriggerType triggerType);
    List<WorkflowTemplate> findByEntityScopeAndTriggerTypeAndEnabled(
            WorkflowTemplate.EntityScope scope, WorkflowTemplate.TriggerType triggerType, boolean enabled);
}
