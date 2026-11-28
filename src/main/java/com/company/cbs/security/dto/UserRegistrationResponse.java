package com.company.cbs.security.dto;

public record UserRegistrationResponse(
        Long id,
        String username,
        String role,
        boolean enabled
) {
}
