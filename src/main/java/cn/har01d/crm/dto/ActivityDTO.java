package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Activity;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record ActivityDTO(
        @NotBlank String subject,
        Activity.ActivityType type,
        Long customerId,
        String description,
        LocalDateTime dueDate,
        boolean completed
) {}
