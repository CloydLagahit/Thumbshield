package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.MicroCard;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/micro-cards")
public class MicroCardController {
    private final MicroCardService service;

    public MicroCardController(MicroCardService service) { this.service = service; }

    @GetMapping
    public List<MicroCard> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<MicroCard> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<MicroCard> create(@Valid @RequestBody MicroCard body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MicroCard> update(@PathVariable Long id, @Valid @RequestBody MicroCard body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setCardId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}