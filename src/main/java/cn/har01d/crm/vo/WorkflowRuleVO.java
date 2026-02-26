package cn.har01d.crm.vo;

import cn.har01d.crm.entity.WorkflowRule;

import java.time.LocalDateTime;

public record WorkflowRuleVO(
        Long id,
        String name,
        String description,
        WorkflowRule.TriggerType triggerType,
        String conditionConfig,
        WorkflowRule.ActionType actionType,
        String actionConfig,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WorkflowRuleVO from(WorkflowRule r) {
        return new WorkflowRuleVO(r.getId(), r.getName(), r.getDescription(),
                r.getTriggerType(), r.getConditionConfig(),
                r.getActionType(), r.getActionConfig(),
                r.isEnabled(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
