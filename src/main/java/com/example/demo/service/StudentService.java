package com.example.demo.service;

import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class StudentService {
    private final StudentRepository repo;

    public StudentService(StudentRepository repo) {
        this.repo = repo;
    }

    public List<Student> getAll() {
        return repo.findAll();
    }

    public Page<Student> findAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Optional<Student> findById(UUID id) {
        return repo.findById(id);
    }

    public Student getById(UUID id) {
        return repo.findById(id).orElse(null);
    }

    public Student create(Student student) {
        if (student.getCreatedAt() == null) {
            student.setCreatedAt(LocalDateTime.now());
        }
        student.setUpdatedAt(LocalDateTime.now());
        if (student.getIsActive() == null) {
            student.setIsActive(true);
        }
        return repo.save(student);
    }

    public Student update(UUID id, Student student) {
        Student old = getById(id);
        if (old == null) {
            return null;
        }

        old.setUserId(student.getUserId());
        old.setStudentCode(student.getStudentCode());
        old.setFullName(student.getFullName());
        old.setDateOfBirth(student.getDateOfBirth());
        old.setGender(student.getGender());
        old.setPersonalIdentificationNumber(student.getPersonalIdentificationNumber());
        old.setDateOfIssue(student.getDateOfIssue());
        old.setCardPlace(student.getCardPlace());
        old.setAddress(student.getAddress());
        old.setCurrentAddress(student.getCurrentAddress());
        old.setDepartmentId(student.getDepartmentId());
        old.setMajorId(student.getMajorId());
        old.setProgramId(student.getProgramId());
        old.setStatus(student.getStatus());
        old.setClassId(student.getClassId());
        old.setAdmissionYear(student.getAdmissionYear());
        old.setCreatedBy(student.getCreatedBy());
        old.setUpdatedBy(student.getUpdatedBy());
        old.setDeletedAt(student.getDeletedAt());
        old.setDeletedBy(student.getDeletedBy());
        old.setIsActive(student.getIsActive());
        old.setUpdatedAt(LocalDateTime.now());

        return repo.save(old);
    }

    public void delete(UUID id) {
        repo.deleteById(id);
    }

    public List<Student> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll();
        }

        List<Student> byName = repo.findByFullNameContainingIgnoreCase(keyword);
        List<Student> byCode = repo.findByStudentCodeContainingIgnoreCase(keyword);
        byCode.stream().filter(student -> !byName.contains(student)).forEach(byName::add);
        return byName;
    }
}

