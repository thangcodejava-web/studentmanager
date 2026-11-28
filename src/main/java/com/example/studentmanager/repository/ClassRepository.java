package com.example.studentmanager.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.studentmanager.entity.StudentClass;

public interface ClassRepository extends JpaRepository<StudentClass, UUID> {
    Optional<StudentClass> findFirstByClassNameIgnoreCase(String className);
    List<StudentClass> findAllByOrderByClassNameAsc();
}
