package cn.har01d.crm.dto;

import cn.har01d.crm.entity.CustomReport;
import jakarta.validation.constraints.NotBlank;

public record CustomReportDTO(
        @NotBlank String name,
        String description,
        CustomReport.ReportType type,
        String config,
        Long ownerId,
        boolean shared
) {}
