package cn.har01d.crm.controller;

import cn.har01d.crm.dto.LeadDTO;
import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.DealRepository;
import cn.har01d.crm.repository.LeadRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.service.NotificationService;
import cn.har01d.crm.vo.LeadVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadRepository repository;
    private final CustomerRepository customerRepository;
    private final DealRepository dealRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LeadController(LeadRepository repository, CustomerRepository customerRepository,
                          DealRepository dealRepository, UserRepository userRepository,
                          NotificationService notificationService) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.dealRepository = dealRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public Page<LeadVO> list(@RequestParam(required = false) String search,
                              @RequestParam(required = false) Lead.LeadStatus status,
                              @RequestParam(required = false) Lead.LeadSource source,
                              @RequestParam(required = false) Long ownerId,
                              Pageable pageable) {
        Page<Lead> leads;
        if (search != null && !search.isBlank()) {
            leads = repository.findByNameContainingIgnoreCase(search, pageable);
        } else if (status != null) {
            leads = repository.findByStatus(status, pageable);
        } else if (source != null) {
            leads = repository.findBySource(source, pageable);
        } else if (ownerId != null) {
            leads = repository.findByOwnerId(ownerId, pageable);
        } else {
            leads = repository.findAll(pageable);
        }
        return leads.map(LeadVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeadVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(l -> ResponseEntity.ok(LeadVO.from(l)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public LeadVO create(@Valid @RequestBody LeadDTO dto) {
        Lead lead = new Lead();
        applyDto(lead, dto);
        checkDuplicate(lead);
        Lead saved = repository.save(lead);
        return LeadVO.from(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadVO> update(@PathVariable Long id, @Valid @RequestBody LeadDTO dto) {
        return repository.findById(id).map(existing -> {
            applyDto(existing, dto);
            return ResponseEntity.ok(LeadVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/check-duplicate")
    public Map<String, Object> checkDuplicate(@PathVariable Long id) {
        return repository.findById(id).map(lead -> {
            List<String> matches = findDuplicateMatches(lead);
            return Map.<String, Object>of("duplicate", !matches.isEmpty(), "matches", matches);
        }).orElse(Map.of("duplicate", false, "matches", List.of()));
    }

    @PostMapping("/{id}/convert")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Map<String, Object>> convertToDeal(@PathVariable Long id,
                                                              @RequestBody(required = false) Map<String, Object> body) {
        return repository.findById(id).map(lead -> {
            if (lead.getStatus() == Lead.LeadStatus.CONVERTED) {
                return ResponseEntity.badRequest().<Map<String, Object>>body(Map.of("error", "Lead already converted"));
            }

            // Create Customer
            Customer customer = new Customer();
            customer.setName(lead.getName());
            customer.setEmail(lead.getEmail());
            customer.setPhone(lead.getPhone());
            customer.setCompany(lead.getCompany());
            customer.setStatus(Customer.CustomerStatus.OPPORTUNITY);
            if (lead.getSource() != null) {
                try {
                    customer.setSource(Customer.CustomerSource.valueOf(lead.getSource().name()));
                } catch (Exception ignored) {}
            }
            customer.setOwner(lead.getOwner());
            Customer savedCustomer = customerRepository.save(customer);

            // Create Deal
            Deal deal = new Deal();
            String dealTitle = body != null && body.containsKey("dealTitle")
                    ? (String) body.get("dealTitle")
                    : "Deal - " + lead.getName();
            deal.setTitle(dealTitle);
            deal.setCustomer(savedCustomer);
            deal.setStage(Deal.DealStage.QUALIFICATION);
            if (body != null && body.containsKey("amount")) {
                deal.setAmount(new BigDecimal(body.get("amount").toString()));
            }
            Deal savedDeal = dealRepository.save(deal);

            // Update Lead
            lead.setStatus(Lead.LeadStatus.CONVERTED);
            lead.setConvertedDeal(savedDeal);
            lead.setConvertedCustomer(savedCustomer);
            lead.setConvertedAt(LocalDateTime.now());
            repository.save(lead);

            notificationService.notifyAllManagers(Notification.NotificationType.DEAL_CREATED,
                    "Lead Converted: " + lead.getName(),
                    "Lead '" + lead.getName() + "' has been converted to deal '" + savedDeal.getTitle() + "'.",
                    "/deals");

            return ResponseEntity.ok(Map.<String, Object>of(
                    "lead", LeadVO.from(lead),
                    "customerId", savedCustomer.getId(),
                    "dealId", savedDeal.getId()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/score")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LeadVO> updateScore(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer score = body.get("score");
        if (score == null) return ResponseEntity.badRequest().build();
        return repository.findById(id).map(lead -> {
            lead.setScore(Math.max(0, Math.min(100, score)));
            return ResponseEntity.ok(LeadVO.from(repository.save(lead)));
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

    private void applyDto(Lead lead, LeadDTO dto) {
        lead.setName(dto.name());
        lead.setEmail(dto.email());
        lead.setPhone(dto.phone());
        lead.setCompany(dto.company());
        lead.setPosition(dto.position());
        lead.setSource(dto.source() != null ? dto.source() : Lead.LeadSource.WEBSITE);
        if (dto.status() != null) lead.setStatus(dto.status());
        if (dto.score() != null) lead.setScore(Math.max(0, Math.min(100, dto.score())));
        lead.setDescription(dto.description());
        if (dto.ownerId() != null) {
            userRepository.findById(dto.ownerId()).ifPresent(lead::setOwner);
        }
    }

    private void checkDuplicate(Lead lead) {
        List<String> matches = findDuplicateMatches(lead);
        if (!matches.isEmpty()) {
            lead.setDuplicate(true);
            lead.setDuplicateOf(String.join("; ", matches));
        }
    }

    private List<String> findDuplicateMatches(Lead lead) {
        List<String> matches = new ArrayList<>();
        if (lead.getEmail() != null && !lead.getEmail().isBlank()) {
            List<Lead> byEmail = repository.findByEmailIgnoreCase(lead.getEmail());
            byEmail.stream().filter(l -> !l.getId().equals(lead.getId()))
                    .forEach(l -> matches.add("Email match: Lead #" + l.getId() + " " + l.getName()));
            customerRepository.findAll().stream()
                    .filter(c -> lead.getEmail().equalsIgnoreCase(c.getEmail()))
                    .forEach(c -> matches.add("Email match: Customer #" + c.getId() + " " + c.getName()));
        }
        if (lead.getPhone() != null && !lead.getPhone().isBlank()) {
            List<Lead> byPhone = repository.findByPhone(lead.getPhone());
            byPhone.stream().filter(l -> !l.getId().equals(lead.getId()))
                    .forEach(l -> matches.add("Phone match: Lead #" + l.getId() + " " + l.getName()));
        }
        return matches;
    }
}
