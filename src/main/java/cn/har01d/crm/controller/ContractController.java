package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ContractDTO;
import cn.har01d.crm.entity.Contract;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.ContractRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.ContractVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractRepository repository;
    private final CustomerRepository customerRepository;
    private final DealRepository dealRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AtomicLong contractSeq = new AtomicLong(System.currentTimeMillis() % 100000);

    public ContractController(ContractRepository repository, CustomerRepository customerRepository,
                              DealRepository dealRepository, UserRepository userRepository,
                              NotificationService notificationService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.dealRepository = dealRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public Page<ContractVO> list(@RequestParam(required = false) Long customerId,
                                 @RequestParam(required = false) Contract.ContractStatus status,
                                 @RequestParam(required = false) String search,
                                 Pageable pageable) {
        Page<Contract> contracts;
        if (customerId != null) {
            contracts = repository.findByCustomerId(customerId, pageable);
        } else if (status != null) {
            contracts = repository.findByStatus(status, pageable);
        } else if (search != null && !search.isBlank()) {
            contracts = repository.findByTitleContainingIgnoreCase(search, pageable);
        } else {
            contracts = repository.findAll(pageable);
        }
        return contracts.map(ContractVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContractVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(c -> ResponseEntity.ok(ContractVO.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ContractVO create(@Valid @RequestBody ContractDTO dto) {
        Contract contract = new Contract();
        contract.setContractNumber("CTR-" + String.format("%05d", contractSeq.incrementAndGet()));
        contract.setTitle(dto.title());
        contract.setAmount(dto.amount());
        contract.setStatus(dto.status() != null ? dto.status() : Contract.ContractStatus.DRAFT);
        contract.setStartDate(dto.startDate());
        contract.setEndDate(dto.endDate());
        contract.setTerms(dto.terms());
        contract.setDescription(dto.description());
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(contract::setCustomer);
        }
        if (dto.dealId() != null) {
            dealRepository.findById(dto.dealId()).ifPresent(contract::setDeal);
        }
        Contract saved = repository.save(contract);
        return ContractVO.from(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> update(@PathVariable Long id, @Valid @RequestBody ContractDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(dto.title());
            existing.setAmount(dto.amount());
            if (dto.status() != null) existing.setStatus(dto.status());
            existing.setStartDate(dto.startDate());
            existing.setEndDate(dto.endDate());
            existing.setTerms(dto.terms());
            existing.setDescription(dto.description());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            }
            if (dto.dealId() != null) {
                dealRepository.findById(dto.dealId()).ifPresent(existing::setDeal);
            }
            return ResponseEntity.ok(ContractVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> submitForApproval(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Contract.ContractStatus.PENDING_APPROVAL);
            Contract saved = repository.save(c);
            notificationService.notifyAllManagers(Notification.NotificationType.GENERAL,
                    "Contract Pending Approval: " + saved.getContractNumber(),
                    "Contract '" + saved.getTitle() + "' is awaiting approval.",
                    "/contracts");
            return ResponseEntity.ok(ContractVO.from(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> approve(@PathVariable Long id, Authentication auth) {
        return repository.findById(id).map(c -> {
            User approver = userRepository.findByUsername(auth.getName()).orElse(null);
            c.setStatus(Contract.ContractStatus.APPROVED);
            c.setApprovedBy(approver);
            c.setApprovedAt(LocalDateTime.now());
            c.setRejectionReason(null);
            return ResponseEntity.ok(ContractVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> reject(@PathVariable Long id, @RequestBody Map<String, String> body, Authentication auth) {
        return repository.findById(id).map(c -> {
            c.setStatus(Contract.ContractStatus.REJECTED);
            c.setRejectionReason(body.get("reason"));
            User rejector = userRepository.findByUsername(auth.getName()).orElse(null);
            c.setApprovedBy(rejector);
            c.setApprovedAt(LocalDateTime.now());
            return ResponseEntity.ok(ContractVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> activate(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Contract.ContractStatus.ACTIVE);
            return ResponseEntity.ok(ContractVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/terminate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContractVO> terminate(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Contract.ContractStatus.TERMINATED);
            return ResponseEntity.ok(ContractVO.from(repository.save(c)));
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
