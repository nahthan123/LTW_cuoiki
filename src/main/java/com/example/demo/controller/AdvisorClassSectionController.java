package com.example.demo.controller;

import com.example.demo.model.AdvisorClassSection;
import com.example.demo.service.AdvisorClassSectionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/advisor-class-sections")
@CrossOrigin
public class AdvisorClassSectionController {
    private final AdvisorClassSectionService service;

    public AdvisorClassSectionController(AdvisorClassSectionService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdvisorClassSection> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public AdvisorClassSection getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<AdvisorClassSection> getByEmployee(@PathVariable UUID employeeId) {
        return service.getByEmployee(employeeId);
    }

    @GetMapping("/class/{studentClassId}")
    public List<AdvisorClassSection> getByStudentClass(@PathVariable UUID studentClassId) {
        return service.getByStudentClass(studentClassId);
    }

    @PostMapping
    public AdvisorClassSection create(@RequestBody AdvisorClassSection record) {
        return service.create(record);
    }

    @PutMapping("/{id}")
    public AdvisorClassSection update(@PathVariable UUID id, @RequestBody AdvisorClassSection record) {
        return service.update(id, record);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
