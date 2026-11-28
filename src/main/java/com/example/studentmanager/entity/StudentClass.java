package com.example.studentmanager.entity;

import java.util.UUID;
import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "classes")
public class StudentClass {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private UUID id;

    @Column(name = "class_name", nullable = false, unique = true, length = 255)
    private String className;

    public StudentClass() {}
    public StudentClass(String className) { this.className = className; }
    public UUID getId() { return id; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
