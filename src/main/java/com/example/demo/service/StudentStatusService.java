package com.example.demo.service;

import com.example.demo.model.StudentStatus;
import com.example.demo.repository.StudentStatusRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StudentStatusService {
    private final StudentStatusRepository repo;

    public StudentStatusService(StudentStatusRepository repo) { this.repo = repo; }

    public List<StudentStatus> getAll() { return repo.findAll(); }

    public Page<StudentStatus> findAll(Pageable pageable) { return repo.findAll(pageable); }

    public Optional<StudentStatus> findById(UUID id) { return repo.findById(id); }

    public StudentStatus create(StudentStatus s) {
        if (s.getCreatedAt() == null) s.setCreatedAt(LocalDateTime.now());
        if (s.getIsActive() == null) s.setIsActive(true);
        return repo.save(s);
    }

    public StudentStatus update(UUID id, StudentStatus s) {
        StudentStatus old = repo.findById(id).orElse(null);
        if (old == null) return null;
        old.setStudentId(s.getStudentId());
        old.setStatusCode(s.getStatusCode());
        old.setStatusName(s.getStatusName());
        old.setStartDate(s.getStartDate());
        old.setEndDate(s.getEndDate());
        old.setDescription(s.getDescription());
        old.setReason(s.getReason());
        old.setIsActive(s.getIsActive());
        old.setUpdatedAt(LocalDateTime.now());
        return repo.save(old);
    }

    public void delete(UUID id) { repo.deleteById(id); }

    public List<StudentStatus> searchByCode(String statusCode) {
        if (statusCode == null || statusCode.isBlank()) {
            return repo.findAll();
        }
        return repo.findByStatusCodeContainingIgnoreCase(statusCode);
    }

    public List<StudentStatus> getByStudent(UUID studentId) { return repo.findByStudentId(studentId); }
}

