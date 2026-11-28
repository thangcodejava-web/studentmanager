package com.example.studentmanager.controller;

import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.studentmanager.entity.StudentClass;
import com.example.studentmanager.service.ClassService;

@Hidden
@RestController
@RequestMapping("/api/classes")
public class ClassController {
    private final ClassService service;
    public ClassController(ClassService service) { this.service = service; }
    public record ClassRequest(String className) {}

    @GetMapping
    public List<StudentClass> listClasses() { return service.getAll(); }
    @GetMapping("/{id}")
    public StudentClass getClassById(@PathVariable UUID id) { return service.getById(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentClass createClass(@RequestBody ClassRequest body) { return service.create(body.className()); }
    @PutMapping("/{id}")
    public StudentClass updateClass(@PathVariable UUID id, @RequestBody ClassRequest body) { return service.update(id, body.className()); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClass(@PathVariable UUID id) { service.delete(id); }
}
