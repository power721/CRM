package cn.har01d.crm.controller;

import cn.har01d.crm.dto.PaymentDTO;
import cn.har01d.crm.entity.Payment;
import cn.har01d.crm.repository.ContractRepository;
import cn.har01d.crm.repository.PaymentRepository;
import cn.har01d.crm.vo.PaymentVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository repository;
    private final ContractRepository contractRepository;

    public PaymentController(PaymentRepository repository, ContractRepository contractRepository) {
        this.repository = repository;
        this.contractRepository = contractRepository;
    }

    @GetMapping
    public Page<PaymentVO> list(@RequestParam(required = false) Long contractId,
                                @RequestParam(required = false) Payment.PaymentStatus status,
                                Pageable pageable) {
        Page<Payment> payments;
        if (contractId != null) {
            payments = repository.findByContractId(contractId, pageable);
        } else if (status != null) {
            payments = repository.findByStatus(status, pageable);
        } else {
            payments = repository.findAll(pageable);
        }
        return payments.map(PaymentVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(p -> ResponseEntity.ok(PaymentVO.from(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/summary")
    public Map<String, BigDecimal> summary(@RequestParam(required = false) Long contractId) {
        if (contractId != null) {
            BigDecimal paid = repository.sumPaidByContractId(contractId);
            var contract = contractRepository.findById(contractId);
            BigDecimal total = contract.map(c -> c.getAmount() != null ? c.getAmount() : BigDecimal.ZERO).orElse(BigDecimal.ZERO);
            BigDecimal receivable = total.subtract(paid);
            return Map.of("paid", paid, "total", total, "receivable", receivable.max(BigDecimal.ZERO));
        }
        return Map.of("totalPaid", repository.totalPaid(), "totalReceivable", repository.totalReceivable());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public PaymentVO create(@Valid @RequestBody PaymentDTO dto) {
        Payment payment = new Payment();
        if (dto.contractId() != null) {
            contractRepository.findById(dto.contractId()).ifPresent(payment::setContract);
        }
        payment.setAmount(dto.amount());
        payment.setDueDate(dto.dueDate());
        payment.setPaymentDate(dto.paymentDate());
        payment.setStatus(dto.status() != null ? dto.status() : Payment.PaymentStatus.PENDING);
        payment.setMethod(dto.method());
        payment.setReference(dto.reference());
        payment.setNotes(dto.notes());
        return PaymentVO.from(repository.save(payment));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PaymentVO> update(@PathVariable Long id, @Valid @RequestBody PaymentDTO dto) {
        return repository.findById(id).map(existing -> {
            if (dto.contractId() != null) {
                contractRepository.findById(dto.contractId()).ifPresent(existing::setContract);
            }
            existing.setAmount(dto.amount());
            existing.setDueDate(dto.dueDate());
            existing.setPaymentDate(dto.paymentDate());
            if (dto.status() != null) existing.setStatus(dto.status());
            existing.setMethod(dto.method());
            existing.setReference(dto.reference());
            existing.setNotes(dto.notes());
            return ResponseEntity.ok(PaymentVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PaymentVO> markPaid(@PathVariable Long id, @RequestBody PaymentDTO dto) {
        return repository.findById(id).map(p -> {
            p.setStatus(Payment.PaymentStatus.PAID);
            p.setPaymentDate(dto.paymentDate() != null ? dto.paymentDate() : java.time.LocalDate.now());
            if (dto.method() != null) p.setMethod(dto.method());
            if (dto.reference() != null) p.setReference(dto.reference());
            return ResponseEntity.ok(PaymentVO.from(repository.save(p)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
