package com.example.demo.controller;

import com.example.demo.model.StudentStatus;
import com.example.demo.service.StudentStatusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-status")
@CrossOrigin
public class StudentStatusController {

    private final StudentStatusService service;

    public StudentStatusController(StudentStatusService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentStatus> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public StudentStatus getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<StudentStatus> getByStudent(@PathVariable UUID studentId) {
        return service.getByStudent(studentId);
    }

    @PostMapping
    public StudentStatus create(@RequestBody StudentStatus status) {
        return service.create(status);
    }

    @PutMapping("/{id}")
    public StudentStatus update(@PathVariable UUID id, @RequestBody StudentStatus status) {
        return service.update(id, status);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @GetMapping("/search")
    public List<StudentStatus> searchByCode(@RequestParam String statusCode) {
        return service.searchByCode(statusCode);
    }
}

