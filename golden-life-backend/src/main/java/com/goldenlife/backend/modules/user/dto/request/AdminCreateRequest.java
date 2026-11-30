package com.goldenlife.backend.modules.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminCreateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email is required")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Mobile number is required")
        @Size(min = 10, max = 15)
        String mobileNumber,

        @NotBlank(message = "Initial password is required")
        @Size(min = 8, max = 100)
        String initialPassword,

        @NotEmpty(message = "At least one role name is required")
        List<String> roleNames
) {
}
