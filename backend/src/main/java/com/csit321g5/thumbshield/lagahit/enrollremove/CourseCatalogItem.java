package com.csit321g5.thumbshield.lagahit.enrollremove;

public record CourseCatalogItem(Long courseId, String courseCode, String title, String description,
                                String educatorName, long deckCount, boolean enrolled, boolean mine) {
}
