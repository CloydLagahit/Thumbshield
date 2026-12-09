package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Deck;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/decks")
public class DeckController {
    private final DeckService service;

    public DeckController(DeckService service) { this.service = service; }

    @GetMapping
    public List<Deck> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Deck> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Deck> create(@Valid @RequestBody Deck body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Deck> update(@PathVariable Long id, @Valid @RequestBody Deck body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setDeckId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}