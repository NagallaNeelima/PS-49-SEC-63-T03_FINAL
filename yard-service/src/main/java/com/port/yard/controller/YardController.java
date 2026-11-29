
package com.port.yard.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.port.yard.entity.YardSlot;
import com.port.yard.dto.AllocationRequest;
import com.port.yard.service.YardSlotService;

@RestController
@RequestMapping("/yard")
public class YardController {

    private final YardSlotService service;

    public YardController(YardSlotService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<YardSlot>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/slot/{id}")
    public ResponseEntity<YardSlot> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping("/slot")
    public ResponseEntity<YardSlot> save(
            @Valid @RequestBody YardSlot slot) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(slot));
    }

    @PutMapping("/slot/{id}")
    public ResponseEntity<YardSlot> update(
            @PathVariable Long id,
            @Valid @RequestBody YardSlot slot) {

        return ResponseEntity.ok(service.update(id, slot));
    }

    @DeleteMapping("/slot/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/slot/{id}/allocate")
    public ResponseEntity<YardSlot> allocate(
            @PathVariable Long id,
            @Valid @RequestBody AllocationRequest request) {

        return ResponseEntity.ok(
                service.allocate(id, request.getContainerId()));
    }

    @PostMapping("/slot/{id}/release")
    public ResponseEntity<YardSlot> release(@PathVariable Long id) {
        return ResponseEntity.ok(service.release(id));
    }
}
