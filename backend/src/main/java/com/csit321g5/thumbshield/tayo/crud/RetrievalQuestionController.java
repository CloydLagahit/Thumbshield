package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.RetrievalQuestion;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/retrieval-questions")
public class RetrievalQuestionController {
    private final RetrievalQuestionService service;

    public RetrievalQuestionController(RetrievalQuestionService service) { this.service = service; }

    @GetMapping
    public List<RetrievalQuestion> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<RetrievalQuestion> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<RetrievalQuestion> create(@Valid @RequestBody RetrievalQuestion body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RetrievalQuestion> update(@PathVariable Long id, @Valid @RequestBody RetrievalQuestion body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setQuestionId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}