package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import java.time.LocalDateTime;
import java.util.List;

/** Everything the learner's Home screen needs, in one response. */
public record LearnerDashboard(
        UserSummary learner,
        Focus focus,
        ActiveSession activeSession,
        long reviewQueueDue,
        Week week,
        List<CourseItem> courses) {

    /** Today's focus minutes against the learner's daily goal. */
    public record Focus(int dailyGoalMin, long todayMin, int goalPercent) {
    }

    /** A focus session that is currently ACTIVE (null in the parent when there is none). */
    public record ActiveSession(Long sessionId, Long deckId, String deckTitle, Integer plannedMin, LocalDateTime startTime) {
    }

    /** Since Monday. A percent is null when there is no data yet. */
    public record Week(long focusMin, long sessionsCompleted, long exitAttempts, long returnedToLesson,
                       Integer checkpointAccuracyPercent, Integer swipeAccuracyPercent) {
    }

    public record CourseItem(Long courseId, String courseCode, String title, List<DeckItem> decks) {
    }

    public record DeckItem(Long deckId, String title, long cardCount) {
    }
}
