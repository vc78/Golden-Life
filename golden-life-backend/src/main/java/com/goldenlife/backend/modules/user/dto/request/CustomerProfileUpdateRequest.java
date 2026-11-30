package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.enums.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerProfileUpdateRequest(

        @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
        String fullName,

        @Email(message = "Enter a valid email address")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        Gender gender,

        @Size(max = 500, message = "Profile image URL cannot exceed 500 characters")
        String profileImageUrl,

        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit Indian mobile number"
        )
        String alternateMobileNumber,

        @Size(max = 50, message = "Preferred language cannot exceed 50 characters")
        String preferredLanguage,

        @Size(max = 100, message = "Occupation cannot exceed 100 characters")
        String occupation
) {
}
