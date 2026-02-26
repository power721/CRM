package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Customer;
import cn.har01d.crm.entity.Tag;
import cn.har01d.crm.repository.CustomerRepository;
import cn.har01d.crm.repository.TagRepository;
import cn.har01d.crm.vo.CustomerVO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

    private final TagRepository tagRepository;
    private final CustomerRepository customerRepository;

    public TagController(TagRepository tagRepository, CustomerRepository customerRepository) {
        this.tagRepository = tagRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Tag> list() {
        return tagRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tag> get(@PathVariable Long id) {
        return tagRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> create(@Valid @RequestBody Tag tag) {
        if (tagRepository.existsByName(tag.getName())) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", "Tag name already exists"));
        }
        tag.setId(null);
        return ResponseEntity.ok(tagRepository.save(tag));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Tag> update(@PathVariable Long id, @Valid @RequestBody Tag tag) {
        return tagRepository.findById(id).map(existing -> {
            existing.setName(tag.getName());
            existing.setColor(tag.getColor());
            return ResponseEntity.ok(tagRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (tagRepository.existsById(id)) {
            tagRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Assign tag to customer
    @PostMapping("/{tagId}/customers/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerVO> addTagToCustomer(@PathVariable Long tagId, @PathVariable Long customerId) {
        Tag tag = tagRepository.findById(tagId).orElse(null);
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (tag == null || customer == null) return ResponseEntity.notFound().build();
        customer.getTags().add(tag);
        return ResponseEntity.ok(CustomerVO.from(customerRepository.save(customer)));
    }

    // Remove tag from customer
    @DeleteMapping("/{tagId}/customers/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<CustomerVO> removeTagFromCustomer(@PathVariable Long tagId, @PathVariable Long customerId) {
        Tag tag = tagRepository.findById(tagId).orElse(null);
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (tag == null || customer == null) return ResponseEntity.notFound().build();
        customer.getTags().remove(tag);
        return ResponseEntity.ok(CustomerVO.from(customerRepository.save(customer)));
    }
}
