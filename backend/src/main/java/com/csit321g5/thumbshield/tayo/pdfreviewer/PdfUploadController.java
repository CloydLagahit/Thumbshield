package com.csit321g5.thumbshield.tayo.pdfreviewer;

import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** TAYO - Upload lessons (PDF to short cards + quiz). EDUCATOR role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/educator")
public class PdfUploadController {

    private final PdfReviewerService pdfReviewer;

    public PdfUploadController(PdfReviewerService pdfReviewer) {
        this.pdfReviewer = pdfReviewer;
    }

    /**
     * Upload a lesson PDF (multipart fields: "file", "courseId", optional "title").
     * The new lesson (deck) is saved inside that course, so learners who joined the course see it.
     */
    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResult upload(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth,
                               @RequestParam("file") MultipartFile file,
                               @RequestParam("courseId") Long courseId,
                               @RequestParam(value = "title", required = false) String title) {
        return pdfReviewer.createFromPdf(auth.userId(), courseId, file, title);
    }
}
