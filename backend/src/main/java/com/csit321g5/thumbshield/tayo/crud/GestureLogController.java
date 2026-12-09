package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.GestureLog;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/gesture-logs")
public class GestureLogController {
    private final GestureLogService service;

    public GestureLogController(GestureLogService service) { this.service = service; }

    @GetMapping
    public List<GestureLog> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<GestureLog> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<GestureLog> create(@Valid @RequestBody GestureLog body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GestureLog> update(@PathVariable Long id, @Valid @RequestBody GestureLog body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setLogId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}