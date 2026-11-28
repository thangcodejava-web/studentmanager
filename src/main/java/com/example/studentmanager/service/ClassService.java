package com.example.studentmanager.service;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.entity.StudentClass;
import com.example.studentmanager.repository.ClassRepository;
import com.example.studentmanager.repository.StudentRepository;

@Service
public class ClassService {
    private final ClassRepository classes;
    private final StudentRepository students;

    public ClassService(ClassRepository classes, StudentRepository students) {
        this.classes = classes;
        this.students = students;
    }

    public List<StudentClass> getAll() { return classes.findAllByOrderByClassNameAsc(); }
    public StudentClass getById(UUID id) {
        return classes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lớp."));
    }
    private String validate(String value) {
        if (value == null || value.isBlank() || value.trim().length() > 255)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên lớp phải có từ 1 đến 255 ký tự.");
        return value.trim();
    }
    private boolean same(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }
    private List<Student> members(String name) {
        return students.findAll().stream().filter(s -> same(s.getClassName(), name)).toList();
    }
    private void checkDuplicate(String name, UUID id) {
        if (classes.findFirstByClassNameIgnoreCase(name).filter(c -> !c.getId().equals(id)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lớp đã tồn tại.");
    }
    @Transactional
    public StudentClass create(String value) {
        String name = validate(value);
        checkDuplicate(name, null);
        return classes.save(new StudentClass(name));
    }
    @Transactional
    public StudentClass update(UUID id, String value) {
        StudentClass existing = getById(id);
        String name = validate(value);
        checkDuplicate(name, id);
        // Keep the original student API field className compatible with V4.
        for (Student student : members(existing.getClassName())) student.setClassName(name);
        existing.setClassName(name);
        return classes.save(existing);
    }
    @Transactional
    public void delete(UUID id) {
        StudentClass existing = getById(id);
        if (!members(existing.getClassName()).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lớp đang có sinh viên, hãy chuyển sinh viên sang lớp khác trước.");
        classes.delete(existing);
    }
    // Existing student clients may still submit a new className. Register it automatically.
    @Transactional
    public String ensureClass(String value) {
        if (value == null || value.isBlank()) return null;
        String name = validate(value);
        return classes.findFirstByClassNameIgnoreCase(name)
            .orElseGet(() -> classes.save(new StudentClass(name))).getClassName();
    }
    @Transactional
    public void importExistingClasses() {
        for (Student student : students.findAll()) ensureClass(student.getClassName());
    }
}
