package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.FocusSession;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/focus-sessions")
public class FocusSessionController {
    private final FocusSessionService service;

    public FocusSessionController(FocusSessionService service) { this.service = service; }

    @GetMapping
    public List<FocusSession> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<FocusSession> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<FocusSession> create(@Valid @RequestBody FocusSession body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FocusSession> update(@PathVariable Long id, @Valid @RequestBody FocusSession body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setSessionId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}