package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository repository;
    private final NotificationService notificationService;

    public CustomerController(CustomerRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Customer> list(@RequestParam(required = false) String search,
                               @RequestParam(required = false) Customer.CustomerStatus status) {
        if (search != null && !search.isBlank()) {
            return repository.findByNameContainingIgnoreCase(search);
        }
        if (status != null) {
            return repository.findByStatus(status);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Customer create(@Valid @RequestBody Customer customer) {
        Customer saved = repository.save(customer);
        notificationService.notifyAll(Notification.NotificationType.CUSTOMER_CREATED,
                "New Customer: " + saved.getName(),
                "A new customer '" + saved.getName() + "' has been created.",
                "/customers");
        return saved;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        return repository.findById(id).map(existing -> {
            Customer.CustomerStatus oldStatus = existing.getStatus();
            existing.setName(customer.getName());
            existing.setEmail(customer.getEmail());
            existing.setPhone(customer.getPhone());
            existing.setCompany(customer.getCompany());
            existing.setStatus(customer.getStatus());
            existing.setIndustry(customer.getIndustry());
            existing.setAddress(customer.getAddress());
            existing.setNotes(customer.getNotes());
            Customer saved = repository.save(existing);
            if (oldStatus != customer.getStatus()) {
                notificationService.notifyAllManagers(Notification.NotificationType.CUSTOMER_STATUS_CHANGED,
                        "Customer Status Changed: " + saved.getName(),
                        "Customer '" + saved.getName() + "' status changed from " + oldStatus + " to " + saved.getStatus(),
                        "/customers");
            }
            return ResponseEntity.ok(saved);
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
