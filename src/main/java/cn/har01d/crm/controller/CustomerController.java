package cn.har01d.crm.controller;

import cn.har01d.crm.dto.CustomerDTO;
import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.CustomerVO;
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
    public List<CustomerVO> list(@RequestParam(required = false) String search,
                                 @RequestParam(required = false) Customer.CustomerStatus status) {
        List<Customer> customers;
        if (search != null && !search.isBlank()) {
            customers = repository.findByNameContainingIgnoreCase(search);
        } else if (status != null) {
            customers = repository.findByStatus(status);
        } else {
            customers = repository.findAll();
        }
        return customers.stream().map(CustomerVO::from).toList();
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
