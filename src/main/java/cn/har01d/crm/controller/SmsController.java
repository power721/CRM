package cn.har01d.crm.controller;

import cn.har01d.crm.dto.SmsMessageDTO;
import cn.har01d.crm.entity.SmsMessage;
import cn.har01d.crm.repository.CampaignRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.LeadRepository;
import cn.har01d.crm.repository.SmsMessageRepository;
import cn.har01d.crm.vo.SmsMessageVO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sms")
public class SmsController {

    private final SmsMessageRepository repository;
    private final CampaignRepository campaignRepository;
    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;

    public SmsController(SmsMessageRepository repository, CampaignRepository campaignRepository,
                         CustomerRepository customerRepository, LeadRepository leadRepository) {
        this.repository = repository;
        this.campaignRepository = campaignRepository;
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
    }

    @GetMapping
    public Page<SmsMessageVO> list(@RequestParam(required = false) Long campaignId,
                                    @RequestParam(required = false) SmsMessage.SmsStatus status,
                                    Pageable pageable) {
        Page<SmsMessage> messages;
        if (campaignId != null) {
            messages = repository.findByCampaignId(campaignId, pageable);
        } else if (status != null) {
            messages = repository.findByStatus(status, pageable);
        } else {
            messages = repository.findAll(pageable);
        }
        return messages.map(SmsMessageVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SmsMessageVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(s -> ResponseEntity.ok(SmsMessageVO.from(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<SmsMessageVO> sendBulk(@RequestBody SmsMessageDTO dto) {
        List<SmsMessageVO> results = new ArrayList<>();
        if (dto.phoneNumbers() == null || dto.phoneNumbers().isEmpty()) {
            return results;
        }
        for (String phone : dto.phoneNumbers()) {
            SmsMessage msg = new SmsMessage();
            msg.setPhoneNumber(phone);
            msg.setContent(dto.content());
            if (dto.campaignId() != null) {
                campaignRepository.findById(dto.campaignId()).ifPresent(msg::setCampaign);
            }
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(msg::setCustomer);
            }
            if (dto.leadId() != null) {
                leadRepository.findById(dto.leadId()).ifPresent(msg::setLead);
            }
            // Simulate sending — in production integrate with SMS gateway
            msg.setStatus(SmsMessage.SmsStatus.SENT);
            msg.setSentAt(LocalDateTime.now());
            results.add(SmsMessageVO.from(repository.save(msg)));
        }
        // Update campaign sent count
        if (dto.campaignId() != null) {
            campaignRepository.findById(dto.campaignId()).ifPresent(c -> {
                c.setSentCount(c.getSentCount() + results.size());
                campaignRepository.save(c);
            });
        }
        return results;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        long total = repository.count();
        long sent = repository.countByStatus(SmsMessage.SmsStatus.SENT);
        long delivered = repository.countByStatus(SmsMessage.SmsStatus.DELIVERED);
        long failed = repository.countByStatus(SmsMessage.SmsStatus.FAILED);
        long pending = repository.countByStatus(SmsMessage.SmsStatus.PENDING);
        return Map.of("total", total, "sent", sent, "delivered", delivered, "failed", failed, "pending", pending);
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
