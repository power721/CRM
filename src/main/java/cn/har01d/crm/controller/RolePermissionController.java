package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Permission;
import cn.har01d.crm.entity.Role;
import cn.har01d.crm.repository.PermissionRepository;
import cn.har01d.crm.repository.RoleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RolePermissionController {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RolePermissionController(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    // ==================== Roles ====================

    @GetMapping
    public List<Map<String, Object>> listRoles() {
        return roleRepository.findAll().stream().map(this::roleToMap).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRole(@PathVariable Long id) {
        return roleRepository.findById(id)
                .map(r -> ResponseEntity.ok(roleToMap(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRole(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return roleRepository.findById(id).map(role -> {
            if (body.containsKey("description")) role.setDescription((String) body.get("description"));
            if (body.containsKey("dataScope")) role.setDataScope(Role.DataScope.valueOf((String) body.get("dataScope")));
            if (body.containsKey("permissionIds")) {
                @SuppressWarnings("unchecked")
                List<Number> ids = (List<Number>) body.get("permissionIds");
                Set<Permission> perms = ids.stream()
                        .map(pid -> permissionRepository.findById(pid.longValue()).orElse(null))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                role.setPermissions(perms);
            }
            return ResponseEntity.ok(roleToMap(roleRepository.save(role)));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ==================== Permissions ====================

    @GetMapping("/permissions")
    public List<Permission> listPermissions() {
        return permissionRepository.findAll();
    }

    @PostMapping("/permissions")
    public Permission createPermission(@RequestBody Permission perm) {
        return permissionRepository.save(perm);
    }

    @DeleteMapping("/permissions/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable Long id) {
        if (permissionRepository.existsById(id)) { permissionRepository.deleteById(id); return ResponseEntity.noContent().build(); }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/permissions/init")
    public List<Permission> initPermissions() {
        List<String[]> defaults = List.of(
                new String[]{"customer:read", "View Customers", "customer"},
                new String[]{"customer:write", "Create/Edit Customers", "customer"},
                new String[]{"customer:delete", "Delete Customers", "customer"},
                new String[]{"contact:read", "View Contacts", "contact"},
                new String[]{"contact:write", "Create/Edit Contacts", "contact"},
                new String[]{"deal:read", "View Deals", "deal"},
                new String[]{"deal:write", "Create/Edit Deals", "deal"},
                new String[]{"deal:delete", "Delete Deals", "deal"},
                new String[]{"contract:read", "View Contracts", "contract"},
                new String[]{"contract:write", "Create/Edit Contracts", "contract"},
                new String[]{"report:read", "View Reports", "report"},
                new String[]{"report:export", "Export Reports", "report"},
                new String[]{"ticket:read", "View Tickets", "ticket"},
                new String[]{"ticket:write", "Create/Edit Tickets", "ticket"},
                new String[]{"system:admin", "System Administration", "system"},
                new String[]{"system:audit", "View Audit Logs", "system"},
                new String[]{"approval:manage", "Manage Approvals", "approval"},
                new String[]{"import:data", "Import Data", "system"},
                new String[]{"export:data", "Export Data", "system"}
        );
        List<Permission> created = new ArrayList<>();
        for (String[] d : defaults) {
            if (!permissionRepository.existsByCode(d[0])) {
                created.add(permissionRepository.save(new Permission(d[0], d[1], d[2])));
            }
        }
        return created;
    }

    private Map<String, Object> roleToMap(Role role) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", role.getId());
        m.put("name", role.getName().name());
        m.put("description", role.getDescription());
        m.put("dataScope", role.getDataScope().name());
        m.put("permissions", role.getPermissions().stream().map(p -> Map.of("id", p.getId(), "code", p.getCode(), "name", p.getName(), "module", p.getModule())).toList());
        return m;
    }
}
