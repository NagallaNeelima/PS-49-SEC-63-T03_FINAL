
package com.port.container.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.port.container.entity.Container;
import com.port.container.service.ContainerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/containers")
public class ContainerController {

    private final ContainerService service;

    public ContainerController(ContainerService service) {
        this.service = service;
    }

    // GET all containers
    @GetMapping
    public ResponseEntity<List<Container>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // GET container by ID
    @GetMapping("/{id}")
    public ResponseEntity<Container> getById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // ADD container
    @PostMapping
    public ResponseEntity<Container> add(
            @Valid @RequestBody Container container) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(container));
    }

    // UPDATE container
    @PutMapping("/{id}")
    public ResponseEntity<Container> update(
            @PathVariable Long id,
            @Valid @RequestBody Container container) {

        return ResponseEntity.ok(
                service.update(id, container));
    }

    // DELETE container
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
