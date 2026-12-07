package com.csit321g5.thumbshield.lagahit.register;

import com.csit321g5.thumbshield.common.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String fname,
        @NotBlank String lname,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters") String password,
        @NotNull UserRole role,
        @Size(max = 150, message = "Course name is too long (150 characters max)") String teachingCourse) {
}
