package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Attachment;

import java.time.LocalDateTime;

public record AttachmentVO(
        Long id,
        String originalName,
        String contentType,
        long fileSize,
        String entityType,
        Long entityId,
        String uploadedBy,
        LocalDateTime createdAt
) {
    public static AttachmentVO from(Attachment a) {
        return new AttachmentVO(a.getId(), a.getOriginalName(), a.getContentType(),
                a.getFileSize(), a.getEntityType(), a.getEntityId(),
                a.getUploadedBy(), a.getCreatedAt());
    }
}
