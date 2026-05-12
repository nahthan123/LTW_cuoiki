package com.example.demo.repository;

import com.example.demo.model.StudentClassSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentClassSectionRepository extends JpaRepository<StudentClassSection, UUID> {
    List<StudentClassSection> findByStudentId(UUID studentId);
    List<StudentClassSection> findByStudentClassId(UUID studentClassId);
}
