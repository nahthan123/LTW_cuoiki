package com.example.demo.service;

import com.example.demo.model.StudentClass;
import com.example.demo.repository.StudentClassRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StudentClassService {
    private final StudentClassRepository repo;

    public StudentClassService(StudentClassRepository repo) {
        this.repo = repo;
    }

    public List<StudentClass> getAll() {
        return repo.findAll();
    }

    public StudentClass getById(UUID id) {
        return repo.findById(id).orElse(null);
    }

    public StudentClass create(StudentClass studentClass) {
        if (studentClass.getCreatedAt() == null) {
            studentClass.setCreatedAt(LocalDateTime.now());
        }
        studentClass.setUpdatedAt(LocalDateTime.now());
        if (studentClass.getIsActive() == null) {
            studentClass.setIsActive(true);
        }
        return repo.save(studentClass);
    }

    public StudentClass update(UUID id, StudentClass studentClass) {
        StudentClass old = getById(id);
        if (old == null) {
            return null;
        }

        old.setClassCode(studentClass.getClassCode());
        old.setClassName(studentClass.getClassName());
        old.setCourseYear(studentClass.getCourseYear());
        old.setMajorId(studentClass.getMajorId());
        old.setDepartmentId(studentClass.getDepartmentId());
        old.setAdvisorId(studentClass.getAdvisorId());
        old.setCreatedBy(studentClass.getCreatedBy());
        old.setUpdatedBy(studentClass.getUpdatedBy());
        old.setDeletedAt(studentClass.getDeletedAt());
        old.setDeletedBy(studentClass.getDeletedBy());
        old.setIsActive(studentClass.getIsActive());
        old.setUpdatedAt(LocalDateTime.now());

        return repo.save(old);
    }

    public void delete(UUID id) {
        repo.deleteById(id);
    }

    public List<StudentClass> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll();
        }
        List<StudentClass> byCode = repo.findByClassCodeContainingIgnoreCase(keyword);
        List<StudentClass> byName = repo.findByClassNameContainingIgnoreCase(keyword);
        byName.stream().filter(item -> !byCode.contains(item)).forEach(byCode::add);
        return byCode;
    }
}

