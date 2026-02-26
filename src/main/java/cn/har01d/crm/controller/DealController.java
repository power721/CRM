package cn.har01d.crm.controller;

import cn.har01d.crm.dto.DealDTO;
import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.service.WorkflowService;
import cn.har01d.crm.entity.WorkflowRule;
import cn.har01d.crm.vo.DealVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealRepository repository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;
    private final WorkflowService workflowService;

    public DealController(DealRepository repository, CustomerRepository customerRepository, NotificationService notificationService, WorkflowService workflowService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
        this.workflowService = workflowService;
    }

    @GetMapping
    public Page<DealVO> list(@RequestParam(required = false) Long customerId,
                             @RequestParam(required = false) Deal.DealStage stage,
                             Pageable pageable) {
        Page<Deal> deals;
        if (customerId != null) {
            deals = repository.findByCustomerId(customerId, pageable);
        } else if (stage != null) {
            deals = repository.findByStage(stage, pageable);
        } else {
            deals = repository.findAll(pageable);
        }
        return deals.map(DealVO::from);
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
        deal.setProbability(dto.probability());
        deal.setDescription(dto.description());
        Deal saved = repository.save(deal);
        notificationService.notifyAllManagers(Notification.NotificationType.DEAL_CREATED,
                "New Deal: " + saved.getTitle(),
                "A new deal '" + saved.getTitle() + "' has been created.",
                "/deals");
        Map<String, Object> ctx = new HashMap<>();
        ctx.put("entityType", "deal");
        ctx.put("entityId", saved.getId());
        ctx.put("entityName", saved.getTitle());
        ctx.put("stage", saved.getStage().name());
        if (saved.getCustomer() != null) ctx.put("customerId", saved.getCustomer().getId());
        workflowService.fireTrigger(WorkflowRule.TriggerType.DEAL_CREATED, ctx);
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
            existing.setProbability(dto.probability());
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
                Map<String, Object> ctx = new HashMap<>();
                ctx.put("entityType", "deal");
                ctx.put("entityId", saved.getId());
                ctx.put("entityName", saved.getTitle());
                ctx.put("oldStage", oldStage.name());
                ctx.put("newStage", saved.getStage().name());
                if (saved.getCustomer() != null) ctx.put("customerId", saved.getCustomer().getId());
                workflowService.fireTrigger(WorkflowRule.TriggerType.DEAL_STAGE_CHANGED, ctx);
            }
            return ResponseEntity.ok(DealVO.from(saved));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DealVO> updateStage(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newStageStr = body.get("stage");
        if (newStageStr == null) return ResponseEntity.badRequest().build();
        Deal.DealStage newStage;
        try { newStage = Deal.DealStage.valueOf(newStageStr); } catch (Exception e) { return ResponseEntity.badRequest().build(); }
        return repository.findById(id).map(existing -> {
            Deal.DealStage oldStage = existing.getStage();
            existing.setStage(newStage);
            Deal saved = repository.save(existing);
            if (oldStage != newStage) {
                Notification.NotificationType type = Notification.NotificationType.DEAL_STAGE_CHANGED;
                if (newStage == Deal.DealStage.CLOSED_WON) type = Notification.NotificationType.DEAL_WON;
                if (newStage == Deal.DealStage.CLOSED_LOST) type = Notification.NotificationType.DEAL_LOST;
                notificationService.notifyAllManagers(type,
                        "Deal Updated: " + saved.getTitle(),
                        "Deal '" + saved.getTitle() + "' stage changed from " + oldStage + " to " + newStage,
                        "/deals");
                Map<String, Object> ctx = new HashMap<>();
                ctx.put("entityType", "deal");
                ctx.put("entityId", saved.getId());
                ctx.put("entityName", saved.getTitle());
                ctx.put("oldStage", oldStage.name());
                ctx.put("newStage", newStage.name());
                if (saved.getCustomer() != null) ctx.put("customerId", saved.getCustomer().getId());
                workflowService.fireTrigger(WorkflowRule.TriggerType.DEAL_STAGE_CHANGED, ctx);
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
