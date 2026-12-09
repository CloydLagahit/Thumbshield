package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.Admin;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admins")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) { this.service = service; }

    @GetMapping
    public List<Admin> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Admin> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Admin> create(@Valid @RequestBody Admin body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Admin> update(@PathVariable Long id, @Valid @RequestBody Admin body) {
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