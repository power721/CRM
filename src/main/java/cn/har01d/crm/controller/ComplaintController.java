package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ComplaintDTO;
import cn.har01d.crm.entity.Complaint;
import cn.har01d.crm.repository.ComplaintRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.TicketRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.ComplaintVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintRepository repository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public ComplaintController(ComplaintRepository repository, CustomerRepository customerRepository,
                               UserRepository userRepository, TicketRepository ticketRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public Page<ComplaintVO> list(@RequestParam(required = false) String search,
                                  @RequestParam(required = false) Complaint.ComplaintStatus status,
                                  @RequestParam(required = false) Complaint.ComplaintSeverity severity,
                                  Pageable pageable) {
        Page<Complaint> complaints;
        if (search != null && !search.isBlank()) {
            complaints = repository.findByTitleContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            complaints = repository.findByStatus(status, pageable);
        } else if (severity != null) {
            complaints = repository.findBySeverity(severity, pageable);
        } else {
            complaints = repository.findAll(pageable);
        }
        return complaints.map(ComplaintVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(c -> ResponseEntity.ok(ComplaintVO.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ComplaintVO create(@Valid @RequestBody ComplaintDTO dto) {
        Complaint c = new Complaint();
        applyDto(c, dto);
        return ComplaintVO.from(repository.save(c));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComplaintVO> update(@PathVariable Long id, @Valid @RequestBody ComplaintDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(ComplaintVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/investigate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ComplaintVO> investigate(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Complaint.ComplaintStatus.INVESTIGATING);
            return ResponseEntity.ok(ComplaintVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<ComplaintVO> resolve(@PathVariable Long id, @RequestBody ComplaintDTO dto) {
        return repository.findById(id).map(c -> {
            c.setStatus(Complaint.ComplaintStatus.RESOLVED);
            if (dto.rootCause() != null) c.setRootCause(dto.rootCause());
            if (dto.resolution() != null) c.setResolution(dto.resolution());
            if (dto.preventionMeasures() != null) c.setPreventionMeasures(dto.preventionMeasures());
            c.setResolvedAt(LocalDateTime.now());
            return ResponseEntity.ok(ComplaintVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<ComplaintVO> close(@PathVariable Long id) {
        return repository.findById(id).map(c -> {
            c.setStatus(Complaint.ComplaintStatus.CLOSED);
            return ResponseEntity.ok(ComplaintVO.from(repository.save(c)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(Complaint c, ComplaintDTO dto) {
        c.setTitle(dto.title());
        c.setDescription(dto.description());
        c.setSeverity(dto.severity() != null ? dto.severity() : Complaint.ComplaintSeverity.MEDIUM);
        if (dto.rootCause() != null) c.setRootCause(dto.rootCause());
        if (dto.resolution() != null) c.setResolution(dto.resolution());
        if (dto.preventionMeasures() != null) c.setPreventionMeasures(dto.preventionMeasures());
        if (dto.customerId() != null) customerRepository.findById(dto.customerId()).ifPresent(c::setCustomer);
        else c.setCustomer(null);
        if (dto.handlerId() != null) userRepository.findById(dto.handlerId()).ifPresent(c::setHandler);
        if (dto.ticketId() != null) ticketRepository.findById(dto.ticketId()).ifPresent(c::setTicket);
        else c.setTicket(null);
    }
}
