package cn.har01d.crm.dto;

import cn.har01d.crm.entity.ApprovalFlow;
import jakarta.validation.constraints.NotBlank;

public record ApprovalFlowDTO(
        @NotBlank String title,
        ApprovalFlow.FlowType type,
        String description,
        String entityType,
        Long entityId,
        Long requesterId,
        Long approverId,
        String approvalChain,
        int totalSteps
) {}
