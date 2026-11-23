package com.company.cbs.customer.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String customerCode,
        String name,
        String email,
        String phone,
        LocalDateTime createdAt
) {
}
