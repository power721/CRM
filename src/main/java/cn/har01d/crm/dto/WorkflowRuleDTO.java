package cn.har01d.crm.dto;

import cn.har01d.crm.entity.WorkflowRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkflowRuleDTO(
        @NotBlank String name,
        String description,
        @NotNull WorkflowRule.TriggerType triggerType,
        String conditionConfig,
        @NotNull WorkflowRule.ActionType actionType,
        String actionConfig,
        boolean enabled
) {}
