package com.csit321g5.thumbshield.tayo.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Name and email are required. The other fields are optional: leave one out (null) to keep its
 * current value. Fields that do not belong to the caller's role are ignored.
 */
public record UpdateProfileRequest(
        @NotBlank String fname,
        @NotBlank String lname,
        @NotBlank @Email String email,
        @Min(1) @Max(1440) Integer dailyFocusGoalMin,
        @Pattern(regexp = "TEXT|DIAGRAM|AUDIO", message = "Must be TEXT, DIAGRAM or AUDIO") String preferredContentMode,
        @Pattern(regexp = "HARD_BLOCK|DELAYED_ENTRY", message = "Must be HARD_BLOCK or DELAYED_ENTRY") String strictnessTier,
        @Min(1) @Max(10) Integer passThreshold,
        @Min(0) @Max(3600) Integer cooldownSec,
        @Size(max = 150) String teachingCourse) {
}
