package com.example.studentmanager.controller;

import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.service.StudentService;

@Controller
public class StudentViewController {
    private final StudentService studentService;

    public StudentViewController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    @GetMapping("/students/admin")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping({"/students", "/students/basic"})
    public String viewStudentsPage(Model model,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID edit) {
        model.addAttribute("students", studentService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("newStudent", edit == null ? new Student() : studentService.getById(edit));
        return "students";
    }

    @PostMapping("/students/add")
    public String addStudent(@ModelAttribute("newStudent") Student student) {
        studentService.create(student);
        return "redirect:/students";
    }

    @PostMapping("/students/edit/{id}")
    public String updateStudent(@PathVariable UUID id, @ModelAttribute("newStudent") Student student) {
        studentService.update(id, student);
        return "redirect:/students";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable UUID id) {
        studentService.delete(id);
        return "redirect:/students";
    }

    @GetMapping("/students/adminlte")
    public String viewAdminPage() {
        return "admin_students";
    }
}
