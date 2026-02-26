package cn.har01d.crm.dto;

import cn.har01d.crm.entity.FollowUpRecord;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record FollowUpRecordDTO(
        Long customerId,
        Long contactId,
        FollowUpRecord.FollowUpType type,
        @NotBlank String subject,
        String content,
        LocalDateTime followUpTime,
        Integer duration,
        String result,
        String nextStep
) {}
