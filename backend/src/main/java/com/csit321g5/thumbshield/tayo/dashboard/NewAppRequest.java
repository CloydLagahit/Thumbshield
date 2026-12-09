package com.csit321g5.thumbshield.tayo.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A learner adding a distraction app to their own list. The package name is optional. */
public record NewAppRequest(
        @NotBlank @Size(max = 60) String appLabel,
        @Size(max = 120) String packageName) {
}
