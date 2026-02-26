package cn.har01d.crm.dto;

import java.util.Set;

public record UserDTO(
        String username,
        String password,
        String displayName,
        String email,
        boolean enabled,
        Set<String> roles
) {}
