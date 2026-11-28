package com.example.studentmanager.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.studentmanager.entity.Student;
import com.example.studentmanager.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final ClassService classService;

    public StudentService(StudentRepository studentRepository, ClassService classService) {
        this.studentRepository = studentRepository;
        this.classService = classService;
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public List<Student> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return studentRepository.findAll();
        }
        String value = keyword.trim();
        return studentRepository.findByStudentCodeContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                value, value, value, value);
    }

    public Student getById(UUID id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sinh viên với id: " + id));
    }

    public Student save(Student student) {
        student.setClassName(classService.ensureClass(student.getClassName()));
        return studentRepository.save(student);
    }

    @Transactional
    public Student create(Student student) {
        student.setId(null);
        return save(student);
    }

    @Transactional
    public Student update(UUID id, Student student) {
        Student existing = getById(id);
        existing.setStudentCode(student.getStudentCode());
        existing.setFullName(student.getFullName());
        existing.setEmail(student.getEmail());
        existing.setPhone(student.getPhone());
        existing.setClassName(student.getClassName());
        return save(existing);
    }

    public void delete(UUID id) {
        studentRepository.delete(getById(id));
    }
}