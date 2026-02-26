package cn.har01d.crm.controller;

import cn.har01d.crm.entity.Role;
import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.RoleRepository;
import cn.har01d.crm.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return userRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> get(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(u -> ResponseEntity.ok(toDto(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateUserRequest req) {
        if (userRepository.existsByUsername(req.username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already exists"));
        }
        User user = new User();
        user.setUsername(req.username);
        user.setPassword(passwordEncoder.encode(req.password));
        user.setDisplayName(req.displayName != null ? req.displayName : req.username);
        user.setEmail(req.email);
        user.setEnabled(req.enabled);
        user.setRoles(resolveRoles(req.roles));
        userRepository.save(user);
        return ResponseEntity.ok(toDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody UpdateUserRequest req) {
        return userRepository.findById(id).map(user -> {
            if (req.displayName != null) user.setDisplayName(req.displayName);
            if (req.email != null) user.setEmail(req.email);
            if (req.enabled != null) user.setEnabled(req.enabled);
            if (req.password != null && !req.password.isBlank()) {
                user.setPassword(passwordEncoder.encode(req.password));
            }
            if (req.roles != null) {
                user.setRoles(resolveRoles(req.roles));
            }
            userRepository.save(user);
            return ResponseEntity.ok(toDto(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/roles")
    public List<String> roles() {
        return roleRepository.findAll().stream().map(r -> r.getName().name()).collect(Collectors.toList());
    }

    private Set<Role> resolveRoles(List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return new HashSet<>(Set.of(roleRepository.findByName(Role.RoleName.ROLE_USER).orElseThrow()));
        }
        Set<Role> roles = new HashSet<>();
        for (String name : roleNames) {
            try {
                Role.RoleName roleName = Role.RoleName.valueOf(name);
                roleRepository.findByName(roleName).ifPresent(roles::add);
            } catch (IllegalArgumentException ignored) {}
        }
        return roles.isEmpty()
                ? new HashSet<>(Set.of(roleRepository.findByName(Role.RoleName.ROLE_USER).orElseThrow()))
                : roles;
    }

    private Map<String, Object> toDto(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("displayName", user.getDisplayName());
        map.put("email", user.getEmail());
        map.put("enabled", user.isEnabled());
        map.put("roles", user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toList()));
        map.put("createdAt", user.getCreatedAt());
        map.put("updatedAt", user.getUpdatedAt());
        return map;
    }

    public static class CreateUserRequest {
        public String username;
        public String password;
        public String displayName;
        public String email;
        public boolean enabled = true;
        public List<String> roles;
    }

    public static class UpdateUserRequest {
        public String password;
        public String displayName;
        public String email;
        public Boolean enabled;
        public List<String> roles;
    }
}
