package com.example.demo.repository;

import com.example.demo.model.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StudentStatusRepository extends JpaRepository<StudentStatus, UUID> {
    List<StudentStatus> findByStudentId(UUID studentId);
    List<StudentStatus> findByStatusCodeContainingIgnoreCase(String statusCode);
}
