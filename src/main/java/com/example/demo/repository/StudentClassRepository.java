package com.example.demo.repository;

import com.example.demo.model.StudentClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentClassRepository extends JpaRepository<StudentClass, UUID> {
    List<StudentClass> findByClassCodeContainingIgnoreCase(String classCode);
    List<StudentClass> findByClassNameContainingIgnoreCase(String className);
}
