package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Contract;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ContractVO(
        Long id,
        String contractNumber,
        String title,
        CustomerRef customer,
        DealRef deal,
        BigDecimal amount,
        Contract.ContractStatus status,
        LocalDate startDate,
        LocalDate endDate,
        String terms,
        String description,
        ApproverRef approvedBy,
        LocalDateTime approvedAt,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record CustomerRef(Long id, String name) {}
    public record DealRef(Long id, String title) {}
    public record ApproverRef(Long id, String displayName) {}

    public static ContractVO from(Contract c) {
        CustomerRef cr = c.getCustomer() != null
                ? new CustomerRef(c.getCustomer().getId(), c.getCustomer().getName()) : null;
        DealRef dr = c.getDeal() != null
                ? new DealRef(c.getDeal().getId(), c.getDeal().getTitle()) : null;
        ApproverRef ar = c.getApprovedBy() != null
                ? new ApproverRef(c.getApprovedBy().getId(), c.getApprovedBy().getDisplayName()) : null;
        return new ContractVO(c.getId(), c.getContractNumber(), c.getTitle(),
                cr, dr, c.getAmount(), c.getStatus(),
                c.getStartDate(), c.getEndDate(), c.getTerms(), c.getDescription(),
                ar, c.getApprovedAt(), c.getRejectionReason(),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
