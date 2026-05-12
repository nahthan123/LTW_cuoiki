package com.example.demo.service;

import com.example.demo.model.StudentClassSection;
import com.example.demo.repository.StudentClassSectionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StudentClassSectionService {
    private final StudentClassSectionRepository repo;

    public StudentClassSectionService(StudentClassSectionRepository repo) {
        this.repo = repo;
    }

    public List<StudentClassSection> getAll() {
        return repo.findAll();
    }

    public StudentClassSection getById(UUID id) {
        return repo.findById(id).orElse(null);
    }

    public StudentClassSection create(StudentClassSection record) {
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        record.setUpdatedAt(LocalDateTime.now());
        if (record.getIsActive() == null) {
            record.setIsActive(true);
        }
        return repo.save(record);
    }

    public StudentClassSection update(UUID id, StudentClassSection record) {
        StudentClassSection old = getById(id);
        if (old == null) return null;

        old.setStudentId(record.getStudentId());
        old.setStudentClassId(record.getStudentClassId());
        old.setStatus(record.getStatus());
        old.setNote(record.getNote());
        old.setStartDate(record.getStartDate());
        old.setEndDate(record.getEndDate());
        old.setCreatedBy(record.getCreatedBy());
        old.setUpdatedBy(record.getUpdatedBy());
        old.setDeletedAt(record.getDeletedAt());
        old.setDeletedBy(record.getDeletedBy());
        old.setIsActive(record.getIsActive());
        old.setUpdatedAt(LocalDateTime.now());
        return repo.save(old);
    }

    public void delete(UUID id) {
        repo.deleteById(id);
    }

    public List<StudentClassSection> getByStudent(UUID studentId) {
        return repo.findByStudentId(studentId);
    }

    public List<StudentClassSection> getByStudentClass(UUID studentClassId) {
        return repo.findByStudentClassId(studentClassId);
    }
}
