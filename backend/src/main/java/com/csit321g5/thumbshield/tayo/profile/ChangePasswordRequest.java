package com.csit321g5.thumbshield.tayo.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters") String newPassword) {
}
