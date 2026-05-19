package com.example.demo.controller;

import com.example.demo.model.StudentStatus;
import com.example.demo.service.StudentStatusService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping({"/api/student-statuses", "/api/student-status"})
@Validated
public class StudentStatusController {
    private final StudentStatusService service;
    public StudentStatusController(StudentStatusService service) { this.service = service; }

    @GetMapping
    public Page<StudentStatus> list(Pageable pageable) { return service.findAll(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<StudentStatus> get(@PathVariable UUID id) {
        return service.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StudentStatus> create(@Valid @RequestBody StudentStatus s){
        StudentStatus created = service.create(s);
        return ResponseEntity.created(URI.create("/api/student-status/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentStatus> update(@PathVariable UUID id, @Valid @RequestBody StudentStatus s){
        if (!service.findById(id).isPresent()) return ResponseEntity.notFound().build();
        StudentStatus updated = service.update(id, s);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
