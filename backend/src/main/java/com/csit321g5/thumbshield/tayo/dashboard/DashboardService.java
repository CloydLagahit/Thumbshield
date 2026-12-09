package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.entity.CardProgress;
import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Deck;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.FocusSession;
import com.csit321g5.thumbshield.common.entity.FocusStatus;
import com.csit321g5.thumbshield.common.entity.GestureLog;
import com.csit321g5.thumbshield.common.entity.InterceptionEvent;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.repository.CardProgressRepository;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.DeckRepository;
import com.csit321g5.thumbshield.common.repository.EducatorRepository;
import com.csit321g5.thumbshield.common.repository.EnrollmentRepository;
import com.csit321g5.thumbshield.common.repository.FocusSessionRepository;
import com.csit321g5.thumbshield.common.repository.GestureLogRepository;
import com.csit321g5.thumbshield.common.repository.InterceptionEventRepository;
import com.csit321g5.thumbshield.common.repository.LearnerRepository;
import com.csit321g5.thumbshield.common.repository.MicroCardRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Set;

/** Builds the two dashboards by reading existing records and doing the math here. */
@Service
public class DashboardService {

    private static final int DEFAULT_DAILY_GOAL_MIN = 60;
    private static final String OUTCOME_RETURNED = "RETURNED_TO_LESSON";

    private final LearnerRepository learners;
    private final EducatorRepository educators;
    private final FocusSessionRepository focusSessions;
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final DeckRepository decks;
    private final MicroCardRepository cards;
    private final CardProgressRepository progress;
    private final InterceptionEventRepository events;
    private final GestureLogRepository gestures;

    public DashboardService(LearnerRepository learners, EducatorRepository educators,
                            FocusSessionRepository focusSessions, EnrollmentRepository enrollments,
                            CourseRepository courses, DeckRepository decks, MicroCardRepository cards,
                            CardProgressRepository progress, InterceptionEventRepository events,
                            GestureLogRepository gestures) {
        this.learners = learners;
        this.educators = educators;
        this.focusSessions = focusSessions;
        this.enrollments = enrollments;
        this.courses = courses;
        this.decks = decks;
        this.cards = cards;
        this.progress = progress;
        this.events = events;
        this.gestures = gestures;
    }

    // ------------------------------------------------------------------ learner

    @Transactional(readOnly = true)
    public LearnerDashboard learnerDashboard(Long learnerId) {
        Learner learner = learners.findById(learnerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Learner not found."));

        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();

        List<FocusSession> sessions = focusSessions.findByLearnerUserId(learnerId);

        // Focus time today vs the daily goal
        int goal = learner.getDailyFocusGoalMin() == null ? DEFAULT_DAILY_GOAL_MIN : learner.getDailyFocusGoalMin();
        long todayMin = focusMinutes(sessions, startOfToday);
        int goalPercent = goal <= 0 ? 0 : (int) Math.min(100, todayMin * 100 / goal);
        LearnerDashboard.Focus focus = new LearnerDashboard.Focus(goal, todayMin, goalPercent);

        // Session that is running right now (if any)
        LearnerDashboard.ActiveSession active = null;
        for (FocusSession session : sessions) {
            if (session.getStatus() == FocusStatus.ACTIVE) {
                Deck deck = session.getDeck();
                active = new LearnerDashboard.ActiveSession(
                        session.getSessionId(),
                        deck == null ? null : deck.getDeckId(),
                        deck == null ? null : deck.getTitle(),
                        session.getPlannedMin(),
                        session.getStartTime());
                break;
            }
        }

        // Cards waiting for spaced review
        long reviewDue = progress.countByLearnerUserIdAndNextReviewAtLessThanEqual(learnerId, LocalDateTime.now());

        // This week's numbers
        List<InterceptionEvent> weekEvents = events.findBySessionLearnerUserId(learnerId).stream()
                .filter(e -> e.getTriggeredAt() != null && !e.getTriggeredAt().isBefore(startOfWeek))
                .toList();
        long answered = weekEvents.stream().filter(e -> e.getIsCorrect() != null).count();
        long correct = weekEvents.stream().filter(e -> Boolean.TRUE.equals(e.getIsCorrect())).count();
        long returned = weekEvents.stream().filter(e -> OUTCOME_RETURNED.equalsIgnoreCase(e.getOutcome())).count();

        List<GestureLog> weekGestures = gestures.findBySessionLearnerUserId(learnerId).stream()
                .filter(g -> g.getLoggedAt() != null && !g.getLoggedAt().isBefore(startOfWeek))
                .toList();
        long gestureTotal = weekGestures.stream().filter(g -> g.getIsAccurate() != null).count();
        long gestureAccurate = weekGestures.stream().filter(g -> Boolean.TRUE.equals(g.getIsAccurate())).count();

        long sessionsCompleted = sessions.stream()
                .filter(s -> s.getStatus() == FocusStatus.COMPLETED && s.getStartTime() != null
                        && !s.getStartTime().isBefore(startOfWeek))
                .count();

        LearnerDashboard.Week week = new LearnerDashboard.Week(
                focusMinutes(sessions, startOfWeek), sessionsCompleted,
                weekEvents.size(), returned,
                percent(correct, answered), percent(gestureAccurate, gestureTotal));

        // Courses the learner is enrolled in, with their decks
        List<LearnerDashboard.CourseItem> courseItems = new ArrayList<>();
        for (Enrollment enrollment : enrollments.findByIdLearnerId(learnerId)) {
            Course course = enrollment.getCourse();
            List<LearnerDashboard.DeckItem> deckItems = new ArrayList<>();
            for (Deck deck : decks.findByCourseCourseId(course.getCourseId())) {
                deckItems.add(new LearnerDashboard.DeckItem(
                        deck.getDeckId(), deck.getTitle(), cards.countByDeckDeckId(deck.getDeckId())));
            }
            courseItems.add(new LearnerDashboard.CourseItem(
                    course.getCourseId(), course.getCourseCode(), course.getTitle(), deckItems));
        }

        return new LearnerDashboard(UserSummary.from(learner), focus, active, reviewDue, week, courseItems);
    }

    // ----------------------------------------------------------------- educator

    @Transactional(readOnly = true)
    public EducatorDashboard educatorDashboard(Long educatorId) {
        Educator educator = educators.findById(educatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Educator not found."));

        List<EducatorDashboard.CourseStats> courseStats = new ArrayList<>();
        Set<Long> distinctLearners = new HashSet<>();
        int totalDecks = 0;
        long totalCards = 0;

        for (Course course : courses.findByEducatorUserId(educatorId)) {
            Long courseId = course.getCourseId();

            List<Enrollment> courseEnrollments = enrollments.findByIdCourseId(courseId);
            for (Enrollment enrollment : courseEnrollments) {
                distinctLearners.add(enrollment.getId().getLearnerId());
            }

            List<EducatorDashboard.DeckStats> deckStats = new ArrayList<>();
            long courseCards = 0;
            for (Deck deck : decks.findByCourseCourseId(courseId)) {
                long deckCards = cards.countByDeckDeckId(deck.getDeckId());
                courseCards += deckCards;
                deckStats.add(new EducatorDashboard.DeckStats(
                        deck.getDeckId(), deck.getTitle(), deckCards,
                        averageMastery(progress.findByCardDeckDeckId(deck.getDeckId()))));
            }

            List<InterceptionEvent> courseEvents = events.findBySessionDeckCourseCourseId(courseId);
            long answered = courseEvents.stream().filter(e -> e.getIsCorrect() != null).count();
            long correct = courseEvents.stream().filter(e -> Boolean.TRUE.equals(e.getIsCorrect())).count();

            totalDecks += deckStats.size();
            totalCards += courseCards;
            courseStats.add(new EducatorDashboard.CourseStats(
                    courseId, course.getCourseCode(), course.getTitle(),
                    courseEnrollments.size(), deckStats.size(), courseCards,
                    averageMastery(progress.findByCardDeckCourseCourseId(courseId)),
                    percent(correct, answered), courseEvents.size(),
                    deckStats));
        }

        EducatorDashboard.Totals totals = new EducatorDashboard.Totals(
                courseStats.size(), totalDecks, totalCards, distinctLearners.size());
        return new EducatorDashboard(UserSummary.from(educator), totals, courseStats);
    }

    // ------------------------------------------------------------------ helpers

    /** Minutes of COMPLETED sessions that started on or after "since". */
    private static long focusMinutes(List<FocusSession> sessions, LocalDateTime since) {
        return sessions.stream()
                .filter(s -> s.getStatus() == FocusStatus.COMPLETED
                        && s.getStartTime() != null && s.getEndTime() != null
                        && !s.getStartTime().isBefore(since))
                .mapToLong(s -> Math.max(0, Duration.between(s.getStartTime(), s.getEndTime()).toMinutes()))
                .sum();
    }

    /** Whole-number percent, or null when there is nothing to divide by. */
    private static Integer percent(long part, long total) {
        if (total == 0) {
            return null;
        }
        return (int) Math.round(part * 100.0 / total);
    }

    /** Average mastery level to one decimal place, or null when there is no progress data. */
    private static Double averageMastery(List<CardProgress> rows) {
        OptionalDouble average = rows.stream()
                .filter(p -> p.getMasteryLevel() != null)
                .mapToInt(CardProgress::getMasteryLevel)
                .average();
        if (average.isEmpty()) {
            return null;
        }
        return Math.round(average.getAsDouble() * 10.0) / 10.0;
    }
}
