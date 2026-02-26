package cn.har01d.crm.vo;

import cn.har01d.crm.entity.FollowUpRecord;

import java.time.LocalDateTime;

public record FollowUpRecordVO(
        Long id,
        CustomerRef customer,
        ContactRef contact,
        UserRef user,
        FollowUpRecord.FollowUpType type,
        String subject,
        String content,
        LocalDateTime followUpTime,
        Integer duration,
        String result,
        String nextStep,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}
    public record ContactRef(Long id, String name) {}
    public record UserRef(Long id, String displayName) {}

    public static FollowUpRecordVO from(FollowUpRecord r) {
        CustomerRef cRef = r.getCustomer() != null
                ? new CustomerRef(r.getCustomer().getId(), r.getCustomer().getName()) : null;
        ContactRef ctRef = r.getContact() != null
                ? new ContactRef(r.getContact().getId(), r.getContact().getName()) : null;
        UserRef uRef = r.getUser() != null
                ? new UserRef(r.getUser().getId(), r.getUser().getDisplayName()) : null;
        return new FollowUpRecordVO(r.getId(), cRef, ctRef, uRef, r.getType(),
                r.getSubject(), r.getContent(), r.getFollowUpTime(), r.getDuration(),
                r.getResult(), r.getNextStep(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
