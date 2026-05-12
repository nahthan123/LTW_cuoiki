package com.example.demo.controller;

import com.example.demo.model.StudentClassSection;
import com.example.demo.service.StudentClassSectionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-class-sections")
@CrossOrigin
public class StudentClassSectionController {
    private final StudentClassSectionService service;

    public StudentClassSectionController(StudentClassSectionService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudentClassSection> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public StudentClassSection getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<StudentClassSection> getByStudent(@PathVariable UUID studentId) {
        return service.getByStudent(studentId);
    }

    @GetMapping("/class/{studentClassId}")
    public List<StudentClassSection> getByStudentClass(@PathVariable UUID studentClassId) {
        return service.getByStudentClass(studentClassId);
    }

    @PostMapping
    public StudentClassSection create(@RequestBody StudentClassSection record) {
        return service.create(record);
    }

    @PutMapping("/{id}")
    public StudentClassSection update(@PathVariable UUID id, @RequestBody StudentClassSection record) {
        return service.update(id, record);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
