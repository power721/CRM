package cn.har01d.crm.vo;

import cn.har01d.crm.entity.CustomReport;

import java.time.LocalDateTime;

public record CustomReportVO(
        Long id,
        String name,
        String description,
        CustomReport.ReportType type,
        String config,
        OwnerRef owner,
        boolean shared,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record OwnerRef(Long id, String displayName) {}

    public static CustomReportVO from(CustomReport r) {
        OwnerRef oRef = r.getOwner() != null
                ? new OwnerRef(r.getOwner().getId(), r.getOwner().getDisplayName()) : null;
        return new CustomReportVO(r.getId(), r.getName(), r.getDescription(), r.getType(),
                r.getConfig(), oRef, r.isShared(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
