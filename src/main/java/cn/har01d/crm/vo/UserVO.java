package cn.har01d.crm.vo;

import cn.har01d.crm.entity.User;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public record UserVO(
        Long id,
        String username,
        String displayName,
        String email,
        boolean enabled,
        Set<String> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserVO from(User u) {
        Set<String> roles = u.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());
        return new UserVO(u.getId(), u.getUsername(), u.getDisplayName(),
                u.getEmail(), u.isEnabled(), roles, u.getCreatedAt(), u.getUpdatedAt());
    }
}
