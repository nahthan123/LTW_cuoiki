package com.example.demo.repository;

import com.example.demo.model.StudentClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentClassRepository extends JpaRepository<StudentClass, UUID> {
    Optional<StudentClass> findByClassCode(String classCode);
    List<StudentClass> findByClassCodeContainingIgnoreCase(String classCode);
    List<StudentClass> findByClassNameContainingIgnoreCase(String className);
}
