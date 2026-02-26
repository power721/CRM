package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Notification;

import java.time.LocalDateTime;

public record NotificationVO(
        Long id,
        Notification.NotificationType type,
        String title,
        String message,
        String link,
        boolean read,
        LocalDateTime createdAt
) {
    public static NotificationVO from(Notification n) {
        return new NotificationVO(n.getId(), n.getType(), n.getTitle(),
                n.getMessage(), n.getLink(), n.isRead(), n.getCreatedAt());
    }
}
