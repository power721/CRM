package cn.har01d.crm.controller;

import cn.har01d.crm.dto.FollowUpPlanDTO;
import cn.har01d.crm.entity.FollowUpPlan;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.FollowUpPlanRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.FollowUpPlanVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/follow-up-plans")
public class FollowUpPlanController {

    private final FollowUpPlanRepository repository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public FollowUpPlanController(FollowUpPlanRepository repository,
                                   CustomerRepository customerRepository,
                                   UserRepository userRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<FollowUpPlanVO> list(@RequestParam(required = false) Long customerId,
                                      @RequestParam(required = false) FollowUpPlan.PlanStatus status,
                                      Pageable pageable) {
        Page<FollowUpPlan> plans;
        if (customerId != null) {
            plans = repository.findByCustomerId(customerId, pageable);
        } else if (status != null) {
            plans = repository.findByStatus(status, pageable);
        } else {
            plans = repository.findAll(pageable);
        }
        return plans.map(FollowUpPlanVO::from);
    }

    @GetMapping("/customer/{customerId}")
    public List<FollowUpPlanVO> byCustomer(@PathVariable Long customerId) {
        return repository.findByCustomerIdOrderByPlannedTimeAsc(customerId)
                .stream().map(FollowUpPlanVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FollowUpPlanVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(p -> ResponseEntity.ok(FollowUpPlanVO.from(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FollowUpPlanVO create(@Valid @RequestBody FollowUpPlanDTO dto, Authentication auth) {
        FollowUpPlan plan = new FollowUpPlan();
        plan.setSubject(dto.subject());
        plan.setDescription(dto.description());
        plan.setType(dto.type() != null ? dto.type() : cn.har01d.crm.entity.FollowUpRecord.FollowUpType.CALL);
        plan.setPlannedTime(dto.plannedTime());
        plan.setReminderTime(dto.reminderTime());
        plan.setStatus(dto.status() != null ? dto.status() : FollowUpPlan.PlanStatus.PENDING);
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(plan::setCustomer);
        }
        if (auth != null) {
            userRepository.findByUsername(auth.getName()).ifPresent(plan::setUser);
        }
        return FollowUpPlanVO.from(repository.save(plan));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FollowUpPlanVO> update(@PathVariable Long id,
                                                   @Valid @RequestBody FollowUpPlanDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setSubject(dto.subject());
            existing.setDescription(dto.description());
            existing.setType(dto.type() != null ? dto.type() : existing.getType());
            existing.setPlannedTime(dto.plannedTime());
            existing.setReminderTime(dto.reminderTime());
            if (dto.status() != null) {
                existing.setStatus(dto.status());
                if (dto.status() == FollowUpPlan.PlanStatus.COMPLETED) {
                    existing.setCompletedAt(LocalDateTime.now());
                }
            }
            existing.setCompletionNotes(dto.completionNotes());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            }
            return ResponseEntity.ok(FollowUpPlanVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<FollowUpPlanVO> complete(@PathVariable Long id,
                                                     @RequestBody(required = false) Map<String, String> body) {
        return repository.findById(id).map(plan -> {
            plan.setStatus(FollowUpPlan.PlanStatus.COMPLETED);
            plan.setCompletedAt(LocalDateTime.now());
            if (body != null && body.containsKey("notes")) {
                plan.setCompletionNotes(body.get("notes"));
            }
            return ResponseEntity.ok(FollowUpPlanVO.from(repository.save(plan)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<FollowUpPlanVO> cancel(@PathVariable Long id) {
        return repository.findById(id).map(plan -> {
            plan.setStatus(FollowUpPlan.PlanStatus.CANCELLED);
            return ResponseEntity.ok(FollowUpPlanVO.from(repository.save(plan)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
