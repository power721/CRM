package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Activity;
import cn.har01d.crm.repository.ActivityRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityRepository repository;

    public ActivityController(ActivityRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Activity> list(@RequestParam(required = false) Long customerId) {
        if (customerId != null) {
            return repository.findByCustomerId(customerId);
        }
        return repository.findAll();
    }

    @GetMapping("/recent")
    public List<Activity> recent() {
        return repository.findTop10ByOrderByCreatedAtDesc();
    }

    @GetMapping("/pending")
    public List<Activity> pending() {
        return repository.findByCompletedFalseOrderByDueDateAsc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Activity> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Activity create(@Valid @RequestBody Activity activity) {
        return repository.save(activity);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Activity> update(@PathVariable Long id, @Valid @RequestBody Activity activity) {
        return repository.findById(id).map(existing -> {
            existing.setSubject(activity.getSubject());
            existing.setType(activity.getType());
            existing.setCustomer(activity.getCustomer());
            existing.setDescription(activity.getDescription());
            existing.setDueDate(activity.getDueDate());
            existing.setCompleted(activity.isCompleted());
            return ResponseEntity.ok(repository.save(existing));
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
