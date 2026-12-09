package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Learner;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/learners")
public class LearnerController {
    private final LearnerService service;

    public LearnerController(LearnerService service) { this.service = service; }

    @GetMapping
    public List<Learner> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Learner> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Learner> create(@Valid @RequestBody Learner body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Learner> update(@PathVariable Long id, @Valid @RequestBody Learner body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setUserId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}