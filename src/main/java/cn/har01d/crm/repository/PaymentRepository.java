package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Page<Payment> findByContractId(Long contractId, Pageable pageable);
    Page<Payment> findByStatus(Payment.PaymentStatus status, Pageable pageable);
    List<Payment> findByContractId(Long contractId);
    List<Payment> findByStatusAndDueDateBefore(Payment.PaymentStatus status, LocalDate date);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.contract.id = :contractId AND p.status = 'PAID'")
    BigDecimal sumPaidByContractId(Long contractId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'PAID'")
    BigDecimal totalPaid();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'PENDING' OR p.status = 'OVERDUE'")
    BigDecimal totalReceivable();
}
