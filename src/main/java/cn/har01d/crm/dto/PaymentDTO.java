package cn.har01d.crm.dto;

import cn.har01d.crm.entity.Payment;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentDTO(
        Long contractId,
        BigDecimal amount,
        LocalDate dueDate,
        LocalDate paymentDate,
        Payment.PaymentStatus status,
        Payment.PaymentMethod method,
        String reference,
        String notes
) {}
