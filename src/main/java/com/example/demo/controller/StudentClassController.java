package com.example.demo.controller;

import com.example.demo.model.StudentClass;
import com.example.demo.service.StudentClassService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-classes")
@CrossOrigin
public class StudentClassController {

    private final StudentClassService service;

    public StudentClassController(StudentClassService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentClass> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public StudentClass getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public StudentClass create(@RequestBody StudentClass studentClass) {
        return service.create(studentClass);
    }

    @PutMapping("/{id}")
    public StudentClass update(@PathVariable UUID id, @RequestBody StudentClass studentClass) {
        return service.update(id, studentClass);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @GetMapping("/search")
    public List<StudentClass> search(@RequestParam String keyword) {
        return service.search(keyword);
    }
}

