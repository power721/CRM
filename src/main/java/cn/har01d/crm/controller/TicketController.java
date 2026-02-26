package cn.har01d.crm.controller;

import cn.har01d.crm.dto.TicketDTO;
import cn.har01d.crm.entity.Ticket;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.SlaPolicyRepository;
import cn.har01d.crm.repository.TicketRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.TicketVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketRepository repository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final SlaPolicyRepository slaPolicyRepository;

    public TicketController(TicketRepository repository, CustomerRepository customerRepository,
                            UserRepository userRepository, SlaPolicyRepository slaPolicyRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.slaPolicyRepository = slaPolicyRepository;
    }

    @GetMapping
    public Page<TicketVO> list(@RequestParam(required = false) String search,
                                @RequestParam(required = false) Ticket.TicketStatus status,
                                @RequestParam(required = false) Ticket.TicketPriority priority,
                                @RequestParam(required = false) Long assigneeId,
                                Pageable pageable) {
        Page<Ticket> tickets;
        if (search != null && !search.isBlank()) {
            tickets = repository.findByTitleContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            tickets = repository.findByStatus(status, pageable);
        } else if (priority != null) {
            tickets = repository.findByPriority(priority, pageable);
        } else if (assigneeId != null) {
            tickets = repository.findByAssigneeId(assigneeId, pageable);
        } else {
            tickets = repository.findAll(pageable);
        }
        return tickets.map(TicketVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(t -> ResponseEntity.ok(TicketVO.from(t)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long total = repository.count();
        long open = repository.countByStatus(Ticket.TicketStatus.OPEN);
        long inProgress = repository.countByStatus(Ticket.TicketStatus.IN_PROGRESS);
        long pending = repository.countByStatus(Ticket.TicketStatus.PENDING);
        long resolved = repository.countByStatus(Ticket.TicketStatus.RESOLVED);
        long closed = repository.countByStatus(Ticket.TicketStatus.CLOSED);
        return Map.of("total", total, "open", open, "inProgress", inProgress,
                "pending", pending, "resolved", resolved, "closed", closed);
    }

    @PostMapping
    public TicketVO create(@Valid @RequestBody TicketDTO dto) {
        Ticket t = new Ticket();
        applyDto(t, dto);
        // Auto-assign SLA if not specified
        if (t.getSlaPolicy() == null) {
            slaPolicyRepository.findByPriorityAndActiveTrue(t.getPriority()).ifPresent(sla -> {
                t.setSlaPolicy(sla);
                t.setDueDate(LocalDateTime.now().plusHours(sla.getResolutionTimeHours()));
            });
        }
        return TicketVO.from(repository.save(t));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketVO> update(@PathVariable Long id, @Valid @RequestBody TicketDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(TicketVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TicketVO> assign(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        return repository.findById(id).map(t -> {
            Long assigneeId = body.get("assigneeId");
            if (assigneeId != null) userRepository.findById(assigneeId).ifPresent(t::setAssignee);
            if (t.getStatus() == Ticket.TicketStatus.OPEN) t.setStatus(Ticket.TicketStatus.IN_PROGRESS);
            return ResponseEntity.ok(TicketVO.from(repository.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<TicketVO> resolve(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return repository.findById(id).map(t -> {
            t.setStatus(Ticket.TicketStatus.RESOLVED);
            t.setResolution(body.get("resolution"));
            t.setResolvedAt(LocalDateTime.now());
            return ResponseEntity.ok(TicketVO.from(repository.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<TicketVO> close(@PathVariable Long id) {
        return repository.findById(id).map(t -> {
            t.setStatus(Ticket.TicketStatus.CLOSED);
            t.setClosedAt(LocalDateTime.now());
            return ResponseEntity.ok(TicketVO.from(repository.save(t)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyDto(Ticket t, TicketDTO dto) {
        t.setTitle(dto.title());
        t.setDescription(dto.description());
        t.setType(dto.type() != null ? dto.type() : Ticket.TicketType.QUESTION);
        t.setPriority(dto.priority() != null ? dto.priority() : Ticket.TicketPriority.MEDIUM);
        if (dto.resolution() != null) t.setResolution(dto.resolution());
        if (dto.customerId() != null) customerRepository.findById(dto.customerId()).ifPresent(t::setCustomer);
        else t.setCustomer(null);
        if (dto.assigneeId() != null) userRepository.findById(dto.assigneeId()).ifPresent(t::setAssignee);
        if (dto.slaPolicyId() != null) slaPolicyRepository.findById(dto.slaPolicyId()).ifPresent(sla -> {
            t.setSlaPolicy(sla);
            if (t.getDueDate() == null) t.setDueDate(LocalDateTime.now().plusHours(sla.getResolutionTimeHours()));
        });
    }
}
