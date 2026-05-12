package com.example.demo.repository;

import com.example.demo.model.AdvisorClassSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AdvisorClassSectionRepository extends JpaRepository<AdvisorClassSection, UUID> {
    List<AdvisorClassSection> findByEmployeeId(UUID employeeId);
    List<AdvisorClassSection> findByStudentClassId(UUID studentClassId);
}
