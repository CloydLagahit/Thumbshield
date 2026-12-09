package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import java.util.List;

/** Overview of an educator's courses and how learners are doing in them. */
public record EducatorDashboard(UserSummary educator, Totals totals, List<CourseStats> courses) {

    public record Totals(int courses, int decks, long cards, int learners) {
    }

    /** averageMastery and the percent are null when no learner data exists yet. */
    public record CourseStats(Long courseId, String courseCode, String title,
                              int enrolledLearners, int deckCount, long cardCount,
                              Double averageMastery, Integer checkpointAccuracyPercent, long exitAttempts,
                              List<DeckStats> decks) {
    }

    public record DeckStats(Long deckId, String title, long cardCount, Double averageMastery) {
    }
}
