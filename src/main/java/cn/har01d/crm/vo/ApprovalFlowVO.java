package cn.har01d.crm.vo;

import cn.har01d.crm.entity.ApprovalFlow;

import java.time.LocalDateTime;

public record ApprovalFlowVO(
        Long id,
        String title,
        ApprovalFlow.FlowType type,
        String description,
        ApprovalFlow.FlowStatus status,
        String entityType,
        Long entityId,
        UserRef requester,
        UserRef approver,
        UserRef currentApprover,
        int currentStep,
        int totalSteps,
        String approvalChain,
        String comment,
        LocalDateTime submittedAt,
        LocalDateTime approvedAt,
        LocalDateTime rejectedAt,
        LocalDateTime createdAt
) {
    public record UserRef(Long id, String displayName) {}

    public static ApprovalFlowVO from(ApprovalFlow f) {
        UserRef req = f.getRequester() != null ? new UserRef(f.getRequester().getId(), f.getRequester().getDisplayName()) : null;
        UserRef app = f.getApprover() != null ? new UserRef(f.getApprover().getId(), f.getApprover().getDisplayName()) : null;
        UserRef cur = f.getCurrentApprover() != null ? new UserRef(f.getCurrentApprover().getId(), f.getCurrentApprover().getDisplayName()) : null;
        return new ApprovalFlowVO(f.getId(), f.getTitle(), f.getType(), f.getDescription(), f.getStatus(),
                f.getEntityType(), f.getEntityId(), req, app, cur,
                f.getCurrentStep(), f.getTotalSteps(), f.getApprovalChain(), f.getComment(),
                f.getSubmittedAt(), f.getApprovedAt(), f.getRejectedAt(), f.getCreatedAt());
    }
}
