package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ActivityDTO;
import cn.har01d.crm.entity.Activity;
import cn.har01d.crm.entity.Notification;
import cn.har01d.crm.repository.ActivityRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.ActivityVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityRepository repository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;

    public ActivityController(ActivityRepository repository, CustomerRepository customerRepository, NotificationService notificationService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public Page<ActivityVO> list(@RequestParam(required = false) Long customerId,
                                 Pageable pageable) {
        Page<Activity> activities;
        if (customerId != null) {
            activities = repository.findByCustomerId(customerId, pageable);
        } else {
            activities = repository.findAll(pageable);
        }
        return activities.map(ActivityVO::from);
    }

    @GetMapping("/recent")
    public List<ActivityVO> recent() {
        return repository.findTop10ByOrderByCreatedAtDesc().stream().map(ActivityVO::from).toList();
    }

    @GetMapping("/calendar")
    public List<ActivityVO> calendar(@RequestParam String start, @RequestParam String end) {
        LocalDateTime startDate = LocalDateTime.parse(start);
        LocalDateTime endDate = LocalDateTime.parse(end);
        return repository.findByDueDateBetween(startDate, endDate).stream().map(ActivityVO::from).toList();
    }

    @GetMapping("/pending")
    public List<ActivityVO> pending() {
        return repository.findByCompletedFalseOrderByDueDateAsc().stream().map(ActivityVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActivityVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(a -> ResponseEntity.ok(ActivityVO.from(a)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ActivityVO create(@Valid @RequestBody ActivityDTO dto) {
        Activity activity = new Activity();
        activity.setSubject(dto.subject());
        activity.setType(dto.type() != null ? dto.type() : Activity.ActivityType.NOTE);
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(activity::setCustomer);
        }
        activity.setDescription(dto.description());
        activity.setDueDate(dto.dueDate());
        activity.setCompleted(dto.completed());
        return ActivityVO.from(repository.save(activity));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ActivityVO> update(@PathVariable Long id, @Valid @RequestBody ActivityDTO dto) {
        return repository.findById(id).map(existing -> {
            boolean wasCompleted = existing.isCompleted();
            existing.setSubject(dto.subject());
            existing.setType(dto.type() != null ? dto.type() : existing.getType());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            } else {
                existing.setCustomer(null);
            }
            existing.setDescription(dto.description());
            existing.setDueDate(dto.dueDate());
            existing.setCompleted(dto.completed());
            Activity saved = repository.save(existing);
            if (!wasCompleted && dto.completed()) {
                notificationService.notifyAllManagers(Notification.NotificationType.ACTIVITY_COMPLETED,
                        "Activity Completed: " + saved.getSubject(),
                        "Activity '" + saved.getSubject() + "' has been completed.",
                        "/activities");
            }
            return ResponseEntity.ok(ActivityVO.from(saved));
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
