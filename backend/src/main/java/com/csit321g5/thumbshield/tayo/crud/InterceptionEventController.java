package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.InterceptionEvent;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/interception-events")
public class InterceptionEventController {
    private final InterceptionEventService service;

    public InterceptionEventController(InterceptionEventService service) { this.service = service; }

    @GetMapping
    public List<InterceptionEvent> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<InterceptionEvent> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InterceptionEvent> create(@Valid @RequestBody InterceptionEvent body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InterceptionEvent> update(@PathVariable Long id, @Valid @RequestBody InterceptionEvent body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setEventId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}