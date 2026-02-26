package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Activity;

import java.time.LocalDateTime;

public record ActivityVO(
        Long id,
        String subject,
        Activity.ActivityType type,
        CustomerRef customer,
        String description,
        LocalDateTime dueDate,
        boolean completed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}

    public static ActivityVO from(Activity a) {
        CustomerRef ref = a.getCustomer() != null
                ? new CustomerRef(a.getCustomer().getId(), a.getCustomer().getName()) : null;
        return new ActivityVO(a.getId(), a.getSubject(), a.getType(), ref,
                a.getDescription(), a.getDueDate(), a.isCompleted(),
                a.getCreatedAt(), a.getUpdatedAt());
    }
}
