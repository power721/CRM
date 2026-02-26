package cn.har01d.crm.controller;

import cn.har01d.crm.dto.CustomerDTO;
import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.service.WorkflowService;
import cn.har01d.crm.entity.WorkflowRule;
import cn.har01d.crm.vo.CustomerVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository repository;
    private final NotificationService notificationService;
    private final WorkflowService workflowService;

    public CustomerController(CustomerRepository repository, NotificationService notificationService, WorkflowService workflowService) {
        this.repository = repository;
        this.notificationService = notificationService;
        this.workflowService = workflowService;
    }

    @GetMapping
    public Page<CustomerVO> list(@RequestParam(required = false) String search,
                                 @RequestParam(required = false) Customer.CustomerStatus status,
                                 @RequestParam(required = false) Long tagId,
                                 Pageable pageable) {
        Page<Customer> customers;
        if (search != null && !search.isBlank()) {
            customers = repository.findByNameContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            customers = repository.findByStatus(status, pageable);
        } else if (tagId != null) {
            customers = repository.findByTagId(tagId, pageable);
        } else {
            customers = repository.findAll(pageable);
        }
        return customers.map(CustomerVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(c -> ResponseEntity.ok(CustomerVO.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public CustomerVO create(@Valid @RequestBody CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setName(dto.name());
        customer.setEmail(dto.email());
        customer.setPhone(dto.phone());
        customer.setCompany(dto.company());
        customer.setStatus(dto.status() != null ? dto.status() : Customer.CustomerStatus.LEAD);
        customer.setIndustry(dto.industry());
        customer.setAddress(dto.address());
        customer.setNotes(dto.notes());
        Customer saved = repository.save(customer);
        notificationService.notifyAll(Notification.NotificationType.CUSTOMER_CREATED,
                "New Customer: " + saved.getName(),
                "A new customer '" + saved.getName() + "' has been created.",
                "/customers");
        workflowService.fireTrigger(WorkflowRule.TriggerType.CUSTOMER_CREATED, Map.of(
                "entityType", "customer", "entityId", saved.getId(),
                "entityName", saved.getName(), "customerId", saved.getId(),
                "status", saved.getStatus().name()));
        return CustomerVO.from(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerVO> update(@PathVariable Long id, @Valid @RequestBody CustomerDTO dto) {
        return repository.findById(id).map(existing -> {
            Customer.CustomerStatus oldStatus = existing.getStatus();
            existing.setName(dto.name());
            existing.setEmail(dto.email());
            existing.setPhone(dto.phone());
            existing.setCompany(dto.company());
            existing.setStatus(dto.status() != null ? dto.status() : existing.getStatus());
            existing.setIndustry(dto.industry());
            existing.setAddress(dto.address());
            existing.setNotes(dto.notes());
            Customer saved = repository.save(existing);
            if (oldStatus != saved.getStatus()) {
                notificationService.notifyAllManagers(Notification.NotificationType.CUSTOMER_STATUS_CHANGED,
                        "Customer Status Changed: " + saved.getName(),
                        "Customer '" + saved.getName() + "' status changed from " + oldStatus + " to " + saved.getStatus(),
                        "/customers");
                workflowService.fireTrigger(WorkflowRule.TriggerType.CUSTOMER_STATUS_CHANGED, Map.of(
                        "entityType", "customer", "entityId", saved.getId(),
                        "entityName", saved.getName(), "customerId", saved.getId(),
                        "oldStatus", oldStatus.name(), "newStatus", saved.getStatus().name()));
            }
            return ResponseEntity.ok(CustomerVO.from(saved));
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
