package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Educator;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/educators")
public class EducatorController {
    private final EducatorService service;

    public EducatorController(EducatorService service) { this.service = service; }

    @GetMapping
    public List<Educator> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Educator> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Educator> create(@Valid @RequestBody Educator body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Educator> update(@PathVariable Long id, @Valid @RequestBody Educator body) {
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