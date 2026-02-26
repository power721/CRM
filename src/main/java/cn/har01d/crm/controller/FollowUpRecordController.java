package cn.har01d.crm.controller;

import cn.har01d.crm.dto.FollowUpRecordDTO;
import cn.har01d.crm.entity.FollowUpRecord;
import cn.har01d.crm.repository.ContactRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.FollowUpRecordRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.FollowUpRecordVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/follow-up-records")
public class FollowUpRecordController {

    private final FollowUpRecordRepository repository;
    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public FollowUpRecordController(FollowUpRecordRepository repository,
                                     CustomerRepository customerRepository,
                                     ContactRepository contactRepository,
                                     UserRepository userRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<FollowUpRecordVO> list(@RequestParam(required = false) Long customerId,
                                        Pageable pageable) {
        Page<FollowUpRecord> records;
        if (customerId != null) {
            records = repository.findByCustomerId(customerId, pageable);
        } else {
            records = repository.findAll(pageable);
        }
        return records.map(FollowUpRecordVO::from);
    }

    @GetMapping("/customer/{customerId}")
    public List<FollowUpRecordVO> byCustomer(@PathVariable Long customerId) {
        return repository.findByCustomerIdOrderByFollowUpTimeDesc(customerId)
                .stream().map(FollowUpRecordVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FollowUpRecordVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(r -> ResponseEntity.ok(FollowUpRecordVO.from(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FollowUpRecordVO create(@Valid @RequestBody FollowUpRecordDTO dto, Authentication auth) {
        FollowUpRecord record = new FollowUpRecord();
        record.setSubject(dto.subject());
        record.setType(dto.type() != null ? dto.type() : FollowUpRecord.FollowUpType.CALL);
        record.setContent(dto.content());
        record.setFollowUpTime(dto.followUpTime());
        record.setDuration(dto.duration());
        record.setResult(dto.result());
        record.setNextStep(dto.nextStep());
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(record::setCustomer);
        }
        if (dto.contactId() != null) {
            contactRepository.findById(dto.contactId()).ifPresent(record::setContact);
        }
        if (auth != null) {
            userRepository.findByUsername(auth.getName()).ifPresent(record::setUser);
        }
        return FollowUpRecordVO.from(repository.save(record));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FollowUpRecordVO> update(@PathVariable Long id,
                                                     @Valid @RequestBody FollowUpRecordDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setSubject(dto.subject());
            existing.setType(dto.type() != null ? dto.type() : existing.getType());
            existing.setContent(dto.content());
            existing.setFollowUpTime(dto.followUpTime());
            existing.setDuration(dto.duration());
            existing.setResult(dto.result());
            existing.setNextStep(dto.nextStep());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            }
            if (dto.contactId() != null) {
                contactRepository.findById(dto.contactId()).ifPresent(existing::setContact);
            }
            return ResponseEntity.ok(FollowUpRecordVO.from(repository.save(existing)));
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
