package cn.har01d.crm.controller;

import cn.har01d.crm.dto.SlaPolicyDTO;
import cn.har01d.crm.entity.SlaPolicy;
import cn.har01d.crm.repository.SlaPolicyRepository;
import cn.har01d.crm.vo.SlaPolicyVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sla-policies")
public class SlaPolicyController {

    private final SlaPolicyRepository repository;

    public SlaPolicyController(SlaPolicyRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SlaPolicyVO> list() {
        return repository.findAll().stream().map(SlaPolicyVO::from).toList();
    }

    @GetMapping("/active")
    public List<SlaPolicyVO> listActive() {
        return repository.findByActiveTrue().stream().map(SlaPolicyVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SlaPolicyVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(s -> ResponseEntity.ok(SlaPolicyVO.from(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public SlaPolicyVO create(@Valid @RequestBody SlaPolicyDTO dto) {
        SlaPolicy s = new SlaPolicy();
        applyDto(s, dto);
        return SlaPolicyVO.from(repository.save(s));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SlaPolicyVO> update(@PathVariable Long id, @Valid @RequestBody SlaPolicyDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(SlaPolicyVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(SlaPolicy s, SlaPolicyDTO dto) {
        s.setName(dto.name());
        s.setDescription(dto.description());
        s.setResponseTimeHours(dto.responseTimeHours());
        s.setResolutionTimeHours(dto.resolutionTimeHours());
        s.setPriority(dto.priority() != null ? dto.priority() : s.getPriority());
        s.setActive(dto.active());
        s.setEscalationEnabled(dto.escalationEnabled());
        s.setEscalationAfterHours(dto.escalationAfterHours());
    }
}
