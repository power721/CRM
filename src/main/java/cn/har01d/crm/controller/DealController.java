package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealRepository repository;
    private final NotificationService notificationService;

    public DealController(DealRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Deal> list(@RequestParam(required = false) Long customerId,
                           @RequestParam(required = false) Deal.DealStage stage) {
        if (customerId != null) {
            return repository.findByCustomerId(customerId);
        }
        if (stage != null) {
            return repository.findByStage(stage);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Deal> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Deal create(@Valid @RequestBody Deal deal) {
        Deal saved = repository.save(deal);
        notificationService.notifyAllManagers(Notification.NotificationType.DEAL_CREATED,
                "New Deal: " + saved.getTitle(),
                "A new deal '" + saved.getTitle() + "' has been created.",
                "/deals");
        return saved;
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Deal> update(@PathVariable Long id, @Valid @RequestBody Deal deal) {
        return repository.findById(id).map(existing -> {
            Deal.DealStage oldStage = existing.getStage();
            existing.setTitle(deal.getTitle());
            existing.setAmount(deal.getAmount());
            existing.setStage(deal.getStage());
            existing.setCustomer(deal.getCustomer());
            existing.setExpectedCloseDate(deal.getExpectedCloseDate());
            existing.setDescription(deal.getDescription());
            Deal saved = repository.save(existing);
            if (oldStage != deal.getStage()) {
                Notification.NotificationType type = Notification.NotificationType.DEAL_STAGE_CHANGED;
                if (deal.getStage() == Deal.DealStage.CLOSED_WON) type = Notification.NotificationType.DEAL_WON;
                if (deal.getStage() == Deal.DealStage.CLOSED_LOST) type = Notification.NotificationType.DEAL_LOST;
                notificationService.notifyAllManagers(type,
                        "Deal Updated: " + saved.getTitle(),
                        "Deal '" + saved.getTitle() + "' stage changed from " + oldStage + " to " + saved.getStage(),
                        "/deals");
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
