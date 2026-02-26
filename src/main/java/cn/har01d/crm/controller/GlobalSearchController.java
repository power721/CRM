package cn.har01d.crm.controller;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/search")
public class GlobalSearchController {

    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;
    private final DealRepository dealRepository;
    private final ActivityRepository activityRepository;
    private final ProductRepository productRepository;

    public GlobalSearchController(CustomerRepository customerRepository,
                                  ContactRepository contactRepository,
                                  DealRepository dealRepository,
                                  ActivityRepository activityRepository,
                                  ProductRepository productRepository) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.dealRepository = dealRepository;
        this.activityRepository = activityRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public Map<String, Object> search(@RequestParam String q) {
        if (q == null || q.isBlank() || q.length() < 2) {
            return Map.of("results", List.of());
        }

        List<Map<String, Object>> results = new ArrayList<>();

        customerRepository.findByNameContainingIgnoreCase(q).stream().limit(5).forEach(c -> {
            results.add(Map.of("type", "customer", "id", c.getId(), "title", c.getName(),
                    "subtitle", Optional.ofNullable(c.getCompany()).orElse(""),
                    "link", "/customers/" + c.getId() + "/edit"));
        });

        contactRepository.findByNameContainingIgnoreCase(q).stream().limit(5).forEach(c -> {
            results.add(Map.of("type", "contact", "id", c.getId(), "title", c.getName(),
                    "subtitle", Optional.ofNullable(c.getEmail()).orElse(""),
                    "link", "/contacts/" + c.getId() + "/edit"));
        });

        dealRepository.findByTitleContainingIgnoreCase(q).stream().limit(5).forEach(d -> {
            results.add(Map.of("type", "deal", "id", d.getId(), "title", d.getTitle(),
                    "subtitle", d.getStage().name(),
                    "link", "/deals/" + d.getId() + "/edit"));
        });

        activityRepository.findBySubjectContainingIgnoreCase(q).stream().limit(5).forEach(a -> {
            results.add(Map.of("type", "activity", "id", a.getId(), "title", a.getSubject(),
                    "subtitle", a.getType().name(),
                    "link", "/activities/" + a.getId() + "/edit"));
        });

        productRepository.findByNameContainingIgnoreCase(q).stream().limit(5).forEach(p -> {
            results.add(Map.of("type", "product", "id", p.getId(), "title", p.getName(),
                    "subtitle", p.getCategory() != null ? p.getCategory() : "",
                    "link", "/products/" + p.getId() + "/edit"));
        });

        return Map.of("results", results, "total", results.size());
    }
}
