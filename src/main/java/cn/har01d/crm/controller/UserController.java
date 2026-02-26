package cn.har01d.crm.controller;

import cn.har01d.crm.dto.UserDTO;
import cn.har01d.crm.entity.Role;
import cn.har01d.crm.entity.User;
import cn.har01d.crm.repository.RoleRepository;
import cn.har01d.crm.repository.UserRepository;
import cn.har01d.crm.vo.UserVO;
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
    public List<UserVO> list() {
        return userRepository.findAll().stream().map(UserVO::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserVO> get(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(u -> ResponseEntity.ok(UserVO.from(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody UserDTO dto) {
        if (userRepository.existsByUsername(dto.username())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already exists"));
        }
        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setDisplayName(dto.displayName() != null ? dto.displayName() : dto.username());
        user.setEmail(dto.email());
        user.setEnabled(dto.enabled());
        user.setRoles(resolveRoles(dto.roles()));
        userRepository.save(user);
        return ResponseEntity.ok(UserVO.from(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody UserDTO dto) {
        return userRepository.findById(id).map(user -> {
            if (dto.displayName() != null) user.setDisplayName(dto.displayName());
            if (dto.email() != null) user.setEmail(dto.email());
            user.setEnabled(dto.enabled());
            if (dto.password() != null && !dto.password().isBlank()) {
                user.setPassword(passwordEncoder.encode(dto.password()));
            }
            if (dto.roles() != null) {
                user.setRoles(resolveRoles(dto.roles()));
            }
            userRepository.save(user);
            return ResponseEntity.ok(UserVO.from(user));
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

    private Set<Role> resolveRoles(Set<String> roleNames) {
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
}
