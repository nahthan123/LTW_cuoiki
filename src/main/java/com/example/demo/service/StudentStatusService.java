package com.example.demo.service;

import com.example.demo.model.StudentStatus;
import com.example.demo.repository.StudentStatusRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class StudentStatusService {
    private final StudentStatusRepository repo;

    public StudentStatusService(StudentStatusRepository repo) {
        this.repo = repo;
    }

    public List<StudentStatus> getAll() {
        return repo.findAll();
    }

    public StudentStatus getById(UUID id) {
        return repo.findById(id).orElse(null);
    }

    public StudentStatus create(StudentStatus status) {
        if (status.getCreatedAt() == null) {
            status.setCreatedAt(LocalDateTime.now());
        }
        status.setUpdatedAt(LocalDateTime.now());
        if (status.getIsActive() == null) {
            status.setIsActive(true);
        }
        return repo.save(status);
    }

    public StudentStatus update(UUID id, StudentStatus status) {
        StudentStatus old = getById(id);
        if (old == null) {
            return null;
        }

        old.setStudentId(status.getStudentId());
        old.setStatusCode(status.getStatusCode());
        old.setStatusName(status.getStatusName());
        old.setStartDate(status.getStartDate());
        old.setEndDate(status.getEndDate());
        old.setDescription(status.getDescription());
        old.setReason(status.getReason());
        old.setCreatedBy(status.getCreatedBy());
        old.setUpdatedBy(status.getUpdatedBy());
        old.setDeletedAt(status.getDeletedAt());
        old.setDeletedBy(status.getDeletedBy());
        old.setIsActive(status.getIsActive());
        old.setUpdatedAt(LocalDateTime.now());

        return repo.save(old);
    }

    public void delete(UUID id) {
        repo.deleteById(id);
    }

    public List<StudentStatus> searchByCode(String statusCode) {
        if (statusCode == null || statusCode.isBlank()) {
            return repo.findAll();
        }
        return repo.findByStatusCodeContainingIgnoreCase(statusCode);
    }

    public List<StudentStatus> getByStudent(UUID studentId) {
        return repo.findByStudentId(studentId);
    }
}

