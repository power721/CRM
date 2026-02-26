package cn.har01d.crm.dto;

import cn.har01d.crm.entity.FollowUpPlan;
import cn.har01d.crm.entity.FollowUpRecord;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record FollowUpPlanDTO(
        Long customerId,
        @NotBlank String subject,
        String description,
        FollowUpRecord.FollowUpType type,
        LocalDateTime plannedTime,
        LocalDateTime reminderTime,
        FollowUpPlan.PlanStatus status,
        String completionNotes
) {}
