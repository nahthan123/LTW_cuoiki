package com.example.demo.service;

import com.example.demo.model.AdvisorClassSection;
import com.example.demo.repository.AdvisorClassSectionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AdvisorClassSectionService {
    private final AdvisorClassSectionRepository repo;

    public AdvisorClassSectionService(AdvisorClassSectionRepository repo) {
        this.repo = repo;
    }

    public List<AdvisorClassSection> getAll() {
        return repo.findAll();
    }

    public AdvisorClassSection getById(UUID id) {
        return repo.findById(id).orElse(null);
    }

    public AdvisorClassSection create(AdvisorClassSection record) {
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        record.setUpdatedAt(LocalDateTime.now());
        if (record.getIsActive() == null) {
            record.setIsActive(true);
        }
        return repo.save(record);
    }

    public AdvisorClassSection update(UUID id, AdvisorClassSection record) {
        AdvisorClassSection old = getById(id);
        if (old == null) return null;

        old.setEmployeeId(record.getEmployeeId());
        old.setStudentClassId(record.getStudentClassId());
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

    public List<AdvisorClassSection> getByEmployee(UUID employeeId) {
        return repo.findByEmployeeId(employeeId);
    }

    public List<AdvisorClassSection> getByStudentClass(UUID studentClassId) {
        return repo.findByStudentClassId(studentClassId);
    }
}
