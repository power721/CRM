package cn.har01d.crm.vo;

import cn.har01d.crm.entity.Payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PaymentVO(
        Long id,
        ContractRef contract,
        BigDecimal amount,
        LocalDate dueDate,
        LocalDate paymentDate,
        Payment.PaymentStatus status,
        Payment.PaymentMethod method,
        String reference,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public record ContractRef(Long id, String contractNumber, String title, String customerName) {}

    public static PaymentVO from(Payment p) {
        ContractRef cr = p.getContract() != null
                ? new ContractRef(p.getContract().getId(), p.getContract().getContractNumber(),
                    p.getContract().getTitle(),
                    p.getContract().getCustomer() != null ? p.getContract().getCustomer().getName() : null)
                : null;
        return new PaymentVO(p.getId(), cr, p.getAmount(),
                p.getDueDate(), p.getPaymentDate(), p.getStatus(), p.getMethod(),
                p.getReference(), p.getNotes(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
