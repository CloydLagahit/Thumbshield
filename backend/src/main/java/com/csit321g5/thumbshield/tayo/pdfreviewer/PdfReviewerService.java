package com.csit321g5.thumbshield.tayo.pdfreviewer;

import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Deck;
import com.csit321g5.thumbshield.common.entity.MicroCard;
import com.csit321g5.thumbshield.common.entity.QuestionType;
import com.csit321g5.thumbshield.common.entity.RetrievalQuestion;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.DeckRepository;
import com.csit321g5.thumbshield.common.repository.MicroCardRepository;
import com.csit321g5.thumbshield.common.repository.RetrievalQuestionRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lesson PDF uploaded by an educator -> a Deck of MicroCards (+ multiple-choice questions) saved
 * inside one of the educator's own courses. The card and question making is in ReviewerBuilder.
 */
@Service
public class PdfReviewerService {

    private static final int MAX_PAGES = 200;

    private final CourseRepository courses;
    private final DeckRepository decks;
    private final MicroCardRepository cards;
    private final RetrievalQuestionRepository questions;

    public PdfReviewerService(CourseRepository courses, DeckRepository decks,
                              MicroCardRepository cards, RetrievalQuestionRepository questions) {
        this.courses = courses;
        this.decks = decks;
        this.cards = cards;
        this.questions = questions;
    }

    @Transactional
    public UploadResult createFromPdf(Long educatorId, Long courseId, MultipartFile file, String requestedTitle) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a PDF file to upload.");
        }
        String filename = file.getOriginalFilename() == null ? "reviewer.pdf" : file.getOriginalFilename();
        if (!filename.toLowerCase().endsWith(".pdf")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF files are supported.");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read the uploaded file.");
        }
        if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That file is not a real PDF.");
        }

        String text = extractText(bytes);
        if (text.replaceAll("\\s", "").length() < 40) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "No readable text found. Scanned or image-only PDFs are not supported yet.");
        }
        ReviewerBuilder.Result built = ReviewerBuilder.build(text);
        if (built.cards().isEmpty()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Could not make any cards from this PDF.");
        }

        // The lesson goes into one of THIS teacher's courses (never someone else's).
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        if (course.getEducator() == null || !course.getEducator().getUserId().equals(educatorId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only upload lessons to your own course.");
        }

        String title = requestedTitle != null && !requestedTitle.isBlank()
                ? requestedTitle.trim()
                : filename.substring(0, filename.length() - 4).trim();
        if (title.isEmpty()) {
            title = "My lesson";
        }
        if (title.length() > 150) {
            title = title.substring(0, 150);
        }

        Deck deck = new Deck();
        deck.setTitle(title);
        deck.setSourceFile(filename.length() > 250 ? filename.substring(0, 250) : filename);
        deck.setCourse(course);
        deck = decks.save(deck);

        List<MicroCard> saved = new ArrayList<>();
        for (int i = 0; i < built.cards().size(); i++) {
            MicroCard card = new MicroCard();
            card.setDeck(deck);
            card.setPosition(i + 1);
            card.setTitle(built.cards().get(i).title());
            card.setBodyText(built.cards().get(i).body());
            saved.add(cards.save(card));
        }
        for (ReviewerBuilder.Question q : built.questions()) {
            RetrievalQuestion question = new RetrievalQuestion();
            question.setCard(saved.get(q.cardIndex()));
            question.setPrompt(q.prompt());
            question.setQuestionType(QuestionType.MULTIPLE_CHOICE);
            question.setOptions(ReviewerBuilder.toJsonArray(q.options()));
            question.setCorrectAnswer(q.answer());
            questions.save(question);
        }
        return new UploadResult(deck.getDeckId(), course.getCourseId(), title, saved.size(), built.questions().size());
    }

    private String extractText(byte[] bytes) {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            if (document.getNumberOfPages() > MAX_PAGES) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "This PDF is too long (maximum " + MAX_PAGES + " pages).");
            }
            return new PDFTextStripper().getText(document);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Could not read this PDF. It may be password protected or damaged.");
        }
    }
}
