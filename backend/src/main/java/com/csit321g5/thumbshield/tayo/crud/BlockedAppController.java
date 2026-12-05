package com.csit321g5.thumbshield.tayo.crud;

import com.csit321g5.thumbshield.common.entity.BlockedApp;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/blocked-apps")
public class BlockedAppController {
    private final BlockedAppService service;

    public BlockedAppController(BlockedAppService service) { this.service = service; }

    @GetMapping
    public List<BlockedApp> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<BlockedApp> one(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BlockedApp> create(@Valid @RequestBody BlockedApp body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlockedApp> update(@PathVariable Long id, @Valid @RequestBody BlockedApp body) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        body.setBlockedAppId(id);
        return ResponseEntity.ok(service.save(body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}