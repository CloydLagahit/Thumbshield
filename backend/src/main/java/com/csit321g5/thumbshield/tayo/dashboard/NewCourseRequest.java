package com.csit321g5.thumbshield.tayo.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A teacher adding another course to put lessons in. The code is optional (we make one if it is empty). */
public record NewCourseRequest(
        @Size(max = 30) String courseCode,
        @NotBlank @Size(max = 150) String title) {
}
