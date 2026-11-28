package com.company.cbs.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(

        @NotBlank(message = "username is required")
        @Size(min = 4, max = 50, message = "username must contain 4 to 50 characters")
        String username,

        @NotBlank(message = "passowrd is required")
        @Size(min = 12, max = 72, message = "password must contain 12 to 72 characters")
        String password
) {
}
