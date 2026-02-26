package cn.har01d.crm.controller;

import cn.har01d.crm.dto.DealDTO;
import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.DealVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealRepository repository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;

    public DealController(DealRepository repository, CustomerRepository customerRepository, NotificationService notificationService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<DealVO> list(@RequestParam(required = false) Long customerId,
                             @RequestParam(required = false) Deal.DealStage stage) {
        List<Deal> deals;
        if (customerId != null) {
            deals = repository.findByCustomerId(customerId);
        } else if (stage != null) {
            deals = repository.findByStage(stage);
        } else {
            deals = repository.findAll();
        }
        return deals.stream().map(DealVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DealVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(d -> ResponseEntity.ok(DealVO.from(d)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DealVO create(@Valid @RequestBody DealDTO dto) {
        Deal deal = new Deal();
        deal.setTitle(dto.title());
        deal.setAmount(dto.amount());
        deal.setStage(dto.stage() != null ? dto.stage() : Deal.DealStage.QUALIFICATION);
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(deal::setCustomer);
        }
        deal.setExpectedCloseDate(dto.expectedCloseDate());
        deal.setDescription(dto.description());
        Deal saved = repository.save(deal);
        notificationService.notifyAllManagers(Notification.NotificationType.DEAL_CREATED,
                "New Deal: " + saved.getTitle(),
                "A new deal '" + saved.getTitle() + "' has been created.",
                "/deals");
        return DealVO.from(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DealVO> update(@PathVariable Long id, @Valid @RequestBody DealDTO dto) {
        return repository.findById(id).map(existing -> {
            Deal.DealStage oldStage = existing.getStage();
            existing.setTitle(dto.title());
            existing.setAmount(dto.amount());
            existing.setStage(dto.stage() != null ? dto.stage() : existing.getStage());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            } else {
                existing.setCustomer(null);
            }
            existing.setExpectedCloseDate(dto.expectedCloseDate());
            existing.setDescription(dto.description());
            Deal saved = repository.save(existing);
            if (oldStage != saved.getStage()) {
                Notification.NotificationType type = Notification.NotificationType.DEAL_STAGE_CHANGED;
                if (saved.getStage() == Deal.DealStage.CLOSED_WON) type = Notification.NotificationType.DEAL_WON;
                if (saved.getStage() == Deal.DealStage.CLOSED_LOST) type = Notification.NotificationType.DEAL_LOST;
                notificationService.notifyAllManagers(type,
                        "Deal Updated: " + saved.getTitle(),
                        "Deal '" + saved.getTitle() + "' stage changed from " + oldStage + " to " + saved.getStage(),
                        "/deals");
            }
            return ResponseEntity.ok(DealVO.from(saved));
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
