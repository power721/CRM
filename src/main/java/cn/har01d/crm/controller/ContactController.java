package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ContactDTO;
import cn.har01d.crm.entity.Contact;
import cn.har01d.crm.repository.ContactRepository;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.vo.ContactVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactRepository repository;
    private final CustomerRepository customerRepository;

    public ContactController(ContactRepository repository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public Page<ContactVO> list(@RequestParam(required = false) Long customerId,
                                @RequestParam(required = false) String search,
                                Pageable pageable) {
        Page<Contact> contacts;
        if (customerId != null) {
            contacts = repository.findByCustomerId(customerId, pageable);
        } else if (search != null && !search.isBlank()) {
            contacts = repository.findByNameContainingIgnoreCase(search, pageable);
        } else {
            contacts = repository.findAll(pageable);
        }
        return contacts.map(ContactVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(c -> ResponseEntity.ok(ContactVO.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ContactVO create(@Valid @RequestBody ContactDTO dto) {
        Contact contact = new Contact();
        contact.setName(dto.name());
        contact.setEmail(dto.email());
        contact.setPhone(dto.phone());
        contact.setPosition(dto.position());
        if (dto.customerId() != null) {
            customerRepository.findById(dto.customerId()).ifPresent(contact::setCustomer);
        }
        contact.setNotes(dto.notes());
        return ContactVO.from(repository.save(contact));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ContactVO> update(@PathVariable Long id, @Valid @RequestBody ContactDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setName(dto.name());
            existing.setEmail(dto.email());
            existing.setPhone(dto.phone());
            existing.setPosition(dto.position());
            if (dto.customerId() != null) {
                customerRepository.findById(dto.customerId()).ifPresent(existing::setCustomer);
            } else {
                existing.setCustomer(null);
            }
            existing.setNotes(dto.notes());
            return ResponseEntity.ok(ContactVO.from(repository.save(existing)));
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
