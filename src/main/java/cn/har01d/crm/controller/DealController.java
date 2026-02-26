package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Deal;
import cn.har01d.crm.repository.DealRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealRepository repository;

    public DealController(DealRepository repository) {
        this.repository = repository;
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
        return repository.save(deal);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Deal> update(@PathVariable Long id, @Valid @RequestBody Deal deal) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(deal.getTitle());
            existing.setAmount(deal.getAmount());
            existing.setStage(deal.getStage());
            existing.setCustomer(deal.getCustomer());
            existing.setExpectedCloseDate(deal.getExpectedCloseDate());
            existing.setDescription(deal.getDescription());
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
