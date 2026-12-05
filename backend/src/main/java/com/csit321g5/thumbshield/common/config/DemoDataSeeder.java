package com.csit321g5.thumbshield.common.config;

import com.csit321g5.thumbshield.common.entity.Admin;
import com.csit321g5.thumbshield.common.entity.AppTier;
import com.csit321g5.thumbshield.common.entity.BlockedApp;
import com.csit321g5.thumbshield.common.entity.CardProgress;
import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Deck;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.EnrollmentId;
import com.csit321g5.thumbshield.common.entity.FocusSession;
import com.csit321g5.thumbshield.common.entity.FocusStatus;
import com.csit321g5.thumbshield.common.entity.GestureLog;
import com.csit321g5.thumbshield.common.entity.InterceptionEvent;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.entity.MicroCard;
import com.csit321g5.thumbshield.common.entity.QuestionType;
import com.csit321g5.thumbshield.common.entity.RetrievalQuestion;
import com.csit321g5.thumbshield.common.repository.AdminRepository;
import com.csit321g5.thumbshield.common.repository.BlockedAppRepository;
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
import com.csit321g5.thumbshield.common.repository.RetrievalQuestionRepository;
import com.csit321g5.thumbshield.common.repository.UserRepository;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * Fills an EMPTY database with demo accounts and sample data so the dashboards have something to show.
 * Only runs when thumbshield.seed.enabled=true, and does nothing if any user already exists.
 */
@Component
@ConditionalOnProperty(name = "thumbshield.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final AdminRepository admins;
    private final EducatorRepository educators;
    private final LearnerRepository learners;
    private final CourseRepository courses;
    private final DeckRepository decks;
    private final MicroCardRepository cards;
    private final RetrievalQuestionRepository questions;
    private final EnrollmentRepository enrollments;
    private final BlockedAppRepository blockedApps;
    private final FocusSessionRepository focusSessions;
    private final InterceptionEventRepository events;
    private final GestureLogRepository gestures;
    private final CardProgressRepository progress;
    private final PasswordService passwords;

    public DemoDataSeeder(UserRepository users, AdminRepository admins, EducatorRepository educators,
                          LearnerRepository learners, CourseRepository courses, DeckRepository decks,
                          MicroCardRepository cards, RetrievalQuestionRepository questions,
                          EnrollmentRepository enrollments, BlockedAppRepository blockedApps,
                          FocusSessionRepository focusSessions, InterceptionEventRepository events,
                          GestureLogRepository gestures, CardProgressRepository progress,
                          PasswordService passwords) {
        this.users = users;
        this.admins = admins;
        this.educators = educators;
        this.learners = learners;
        this.courses = courses;
        this.decks = decks;
        this.cards = cards;
        this.questions = questions;
        this.enrollments = enrollments;
        this.blockedApps = blockedApps;
        this.focusSessions = focusSessions;
        this.events = events;
        this.gestures = gestures;
        this.progress = progress;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();

        // ---- accounts
        Admin admin = new Admin();
        admin.setFname("Demo");
        admin.setLname("Admin");
        admin.setEmail("admin@thumbshield.local");
        admin.setPasswordHash(passwords.hash("Admin123!"));
        admin.setPermissionLevel("SUPER");
        admins.save(admin);

        Educator educator = new Educator();
        educator.setFname("Demo");
        educator.setLname("Educator");
        educator.setEmail("educator@thumbshield.local");
        educator.setPasswordHash(passwords.hash("Educator123!"));
        educator.setTeachingCourse("CSIT321 Applications Development and Emerging Technology");
        educators.save(educator);

        Learner learner = new Learner();
        learner.setFname("Demo");
        learner.setLname("Learner");
        learner.setEmail("learner@thumbshield.local");
        learner.setPasswordHash(passwords.hash("Learner123!"));
        learners.save(learner);

        // ---- content: course -> deck -> cards -> questions
        Course course = new Course();
        course.setCourseCode("CSIT321");
        course.setTitle("Applications Development and Emerging Technology");
        course.setDescription("Demo course for ThumbShield.");
        course.setEducator(educator);
        courses.save(course);

        Deck deck = new Deck();
        deck.setTitle("Data Structures Basics");
        deck.setCourse(course);
        decks.save(deck);

        MicroCard stackQueue = card(deck, 1, "Stack vs. Queue",
                "A stack removes the newest item first (LIFO). A queue removes the oldest item first (FIFO).");
        MicroCard linkedList = card(deck, 2, "Linked Lists",
                "A linked list stores items as nodes. Each node points to the next one.");
        MicroCard bigO = card(deck, 3, "Big-O Notation",
                "Big-O describes how running time grows as the input gets bigger.");

        RetrievalQuestion q1 = question(stackQueue, "An undo history removes the most recent action first. Is it a stack or a queue?",
                "[\"Stack\",\"Queue\",\"Tree\",\"Graph\"]", "Stack");
        question(linkedList, "What does each node in a linked list point to?",
                "[\"The next node\",\"The first node\",\"The array index\",\"Nothing\"]", "The next node");
        RetrievalQuestion q3 = question(bigO, "Big-O describes how what grows as the input gets bigger?",
                "[\"Running time\",\"File size\",\"Screen brightness\",\"Battery level\"]", "Running time");

        // ---- learner activity
        Enrollment enrollment = new Enrollment();
        enrollment.setId(new EnrollmentId(learner.getUserId(), course.getCourseId()));
        enrollment.setLearner(learner);
        enrollment.setCourse(course);
        enrollments.save(enrollment);

        BlockedApp social = new BlockedApp();
        social.setLearner(learner);
        social.setPackageName("com.example.socialfeed");
        social.setAppLabel("Social feed app");
        social.setTier(AppTier.HARD_BLOCK);
        blockedApps.save(social);

        BlockedApp chat = new BlockedApp();
        chat.setLearner(learner);
        chat.setPackageName("com.example.chat");
        chat.setAppLabel("Chat app");
        chat.setTier(AppTier.DELAYED_ENTRY);
        blockedApps.save(chat);

        FocusSession first = session(learner, deck, 25, now.minusMinutes(95), now.minusMinutes(70));
        session(learner, deck, 20, now.minusMinutes(50), now.minusMinutes(30));

        event(first, social, q1, now.minusMinutes(90), 4200, true, "ALLOWED_ACCESS");
        event(first, social, q1, now.minusMinutes(82), 6100, false, "RETURNED_TO_LESSON");
        event(first, chat, q3, now.minusMinutes(75), 3900, true, "RETURNED_TO_LESSON");

        gesture(first, stackQueue, "SWIPE_RIGHT", true);
        gesture(first, stackQueue, "SWIPE_LEFT", true);
        gesture(first, linkedList, "SWIPE_RIGHT", true);
        gesture(first, linkedList, "SWIPE_UP", false);
        gesture(first, bigO, "SWIPE_LEFT", true);
        gesture(first, bigO, "SWIPE_RIGHT", true);

        progress(learner, stackQueue, 3, now.minusDays(1), now.minusHours(1));   // due for review
        progress(learner, linkedList, 2, now.minusDays(1), now.plusDays(2));
        progress(learner, bigO, 1, now.minusDays(2), now.plusDays(1));

        System.out.println("""

                ThumbShield demo accounts (password in brackets):
                  admin@thumbshield.local     [Admin123!]
                  educator@thumbshield.local  [Educator123!]
                  learner@thumbshield.local   [Learner123!]
                """);
    }

    private MicroCard card(Deck deck, int position, String title, String body) {
        MicroCard card = new MicroCard();
        card.setDeck(deck);
        card.setPosition(position);
        card.setTitle(title);
        card.setBodyText(body);
        return cards.save(card);
    }

    private RetrievalQuestion question(MicroCard card, String prompt, String options, String correct) {
        RetrievalQuestion question = new RetrievalQuestion();
        question.setCard(card);
        question.setPrompt(prompt);
        question.setQuestionType(QuestionType.MULTIPLE_CHOICE);
        question.setOptions(options);
        question.setCorrectAnswer(correct);
        return questions.save(question);
    }

    private FocusSession session(Learner learner, Deck deck, int plannedMin, LocalDateTime start, LocalDateTime end) {
        FocusSession session = new FocusSession();
        session.setLearner(learner);
        session.setDeck(deck);
        session.setPlannedMin(plannedMin);
        session.setStartTime(start);
        session.setEndTime(end);
        session.setStatus(FocusStatus.COMPLETED);
        return focusSessions.save(session);
    }

    private void event(FocusSession session, BlockedApp app, RetrievalQuestion question,
                       LocalDateTime at, int responseMs, boolean correct, String outcome) {
        InterceptionEvent event = new InterceptionEvent();
        event.setSession(session);
        event.setBlockedApp(app);
        event.setQuestion(question);
        event.setTriggeredAt(at);
        event.setResponseTimeMs(responseMs);
        event.setIsCorrect(correct);
        event.setOutcome(outcome);
        events.save(event);
    }

    private void gesture(FocusSession session, MicroCard card, String type, boolean accurate) {
        GestureLog log = new GestureLog();
        log.setSession(session);
        log.setCard(card);
        log.setGestureType(type);
        log.setIsAccurate(accurate);
        gestures.save(log);
    }

    private void progress(Learner learner, MicroCard card, int mastery, LocalDateTime last, LocalDateTime next) {
        CardProgress row = new CardProgress();
        row.setLearner(learner);
        row.setCard(card);
        row.setMasteryLevel(mastery);
        row.setLastReviewedAt(last);
        row.setNextReviewAt(next);
        progress.save(row);
    }
}
