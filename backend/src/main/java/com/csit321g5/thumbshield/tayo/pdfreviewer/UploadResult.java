package com.csit321g5.thumbshield.tayo.pdfreviewer;

/** What the learner gets back after uploading a PDF. */
public record UploadResult(Long deckId, Long courseId, String title, int cardCount, int questionCount) {
}
