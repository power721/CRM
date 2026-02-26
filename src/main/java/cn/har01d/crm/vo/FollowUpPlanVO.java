package cn.har01d.crm.vo;

import cn.har01d.crm.entity.FollowUpPlan;
import cn.har01d.crm.entity.FollowUpRecord;

import java.time.LocalDateTime;

public record FollowUpPlanVO(
        Long id,
        CustomerRef customer,
        UserRef user,
        String subject,
        String description,
        FollowUpRecord.FollowUpType type,
        LocalDateTime plannedTime,
        LocalDateTime reminderTime,
        boolean reminded,
        FollowUpPlan.PlanStatus status,
        LocalDateTime completedAt,
        String completionNotes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}
    public record UserRef(Long id, String displayName) {}

    public static FollowUpPlanVO from(FollowUpPlan p) {
        CustomerRef cRef = p.getCustomer() != null
                ? new CustomerRef(p.getCustomer().getId(), p.getCustomer().getName()) : null;
        UserRef uRef = p.getUser() != null
                ? new UserRef(p.getUser().getId(), p.getUser().getDisplayName()) : null;
        return new FollowUpPlanVO(p.getId(), cRef, uRef, p.getSubject(), p.getDescription(),
                p.getType(), p.getPlannedTime(), p.getReminderTime(), p.isReminded(),
                p.getStatus(), p.getCompletedAt(), p.getCompletionNotes(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
