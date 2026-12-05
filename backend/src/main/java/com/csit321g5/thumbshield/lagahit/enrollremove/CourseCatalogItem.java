package com.csit321g5.thumbshield.lagahit.enrollremove;

/**
 * One row of the course list a learner can browse. "enrolled" is true if this learner already joined it;
 * "mine" is true for the learner's own "My uploads" course (it has no Join/Leave).
 */
public record CourseCatalogItem(Long courseId, String courseCode, String title, String description,
                                String educatorName, long deckCount, boolean enrolled, boolean mine) {
}
