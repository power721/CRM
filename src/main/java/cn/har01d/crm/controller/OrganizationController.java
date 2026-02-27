package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Organization;
import cn.har01d.crm.repository.OrganizationRepository;
import cn.har01d.crm.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/organizations")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class OrganizationController {

    private final OrganizationRepository repository;
    private final UserRepository userRepository;

    public OrganizationController(OrganizationRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return repository.findAll().stream().map(this::toMap).toList();
    }

    @GetMapping("/tree")
    public List<Map<String, Object>> tree() {
        List<Organization> roots = repository.findByParentIsNullOrderBySortOrder();
        return roots.stream().map(this::toTreeNode).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable Long id) {
        return repository.findById(id).map(o -> ResponseEntity.ok(toMap(o)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody Map<String, Object> body) {
        Organization org = new Organization();
        applyFields(org, body);
        return toMap(repository.save(org));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return repository.findById(id).map(org -> {
            applyFields(org, body);
            return ResponseEntity.ok(toMap(repository.save(org)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) { repository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    private void applyFields(Organization org, Map<String, Object> body) {
        if (body.containsKey("name")) org.setName((String) body.get("name"));
        if (body.containsKey("code")) org.setCode((String) body.get("code"));
        if (body.containsKey("type")) org.setType(Organization.OrgType.valueOf((String) body.get("type")));
        if (body.containsKey("parentId")) {
            Object pid = body.get("parentId");
            if (pid != null) repository.findById(((Number) pid).longValue()).ifPresent(p -> { org.setParent(p); org.setLevel(p.getLevel() + 1); });
            else { org.setParent(null); org.setLevel(0); }
        }
        if (body.containsKey("address")) org.setAddress((String) body.get("address"));
        if (body.containsKey("phone")) org.setPhone((String) body.get("phone"));
        if (body.containsKey("email")) org.setEmail((String) body.get("email"));
        if (body.containsKey("managerId")) {
            Object mid = body.get("managerId");
            if (mid != null) userRepository.findById(((Number) mid).longValue()).ifPresent(org::setManager);
        }
        if (body.containsKey("sortOrder")) org.setSortOrder(((Number) body.get("sortOrder")).intValue());
        if (body.containsKey("enabled")) org.setEnabled((Boolean) body.get("enabled"));
        if (body.containsKey("description")) org.setDescription((String) body.get("description"));
    }

    private Map<String, Object> toMap(Organization o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId()); m.put("name", o.getName()); m.put("code", o.getCode());
        m.put("type", o.getType()); m.put("level", o.getLevel());
        m.put("parentId", o.getParent() != null ? o.getParent().getId() : null);
        m.put("parentName", o.getParent() != null ? o.getParent().getName() : null);
        m.put("address", o.getAddress()); m.put("phone", o.getPhone()); m.put("email", o.getEmail());
        m.put("manager", o.getManager() != null ? Map.of("id", o.getManager().getId(), "displayName", o.getManager().getDisplayName()) : null);
        m.put("sortOrder", o.getSortOrder()); m.put("enabled", o.isEnabled());
        m.put("description", o.getDescription()); m.put("createdAt", o.getCreatedAt());
        return m;
    }

    private Map<String, Object> toTreeNode(Organization o) {
        Map<String, Object> m = toMap(o);
        List<Organization> children = repository.findByParentIdOrderBySortOrder(o.getId());
        m.put("children", children.stream().map(this::toTreeNode).toList());
        return m;
    }
}
