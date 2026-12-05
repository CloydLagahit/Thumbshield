package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.CardProgress;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/card-progress")
public class CardProgressController {
    private final CardProgressService service;

    public CardProgressController(CardProgressService service) { this.service = service; }

    @GetMapping
    public List<CardProgress> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<CardProgress> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CardProgress> create(@Valid @RequestBody CardProgress body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CardProgress> update(@PathVariable Long id, @Valid @RequestBody CardProgress body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setProgressId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}