package cn.har01d.crm.repository;

import cn.har01d.crm.entity.WorkflowRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowRuleRepository extends JpaRepository<WorkflowRule, Long> {
    List<WorkflowRule> findByTriggerTypeAndEnabledTrue(WorkflowRule.TriggerType triggerType);
    List<WorkflowRule> findByEnabledTrue();
}
