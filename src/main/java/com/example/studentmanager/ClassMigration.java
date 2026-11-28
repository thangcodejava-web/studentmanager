package com.example.studentmanager;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.example.studentmanager.service.ClassService;

@Component
@Order(100)
public class ClassMigration implements ApplicationRunner {
    private final ClassService classes;
    public ClassMigration(ClassService classes) { this.classes = classes; }
    @Override
    public void run(ApplicationArguments args) { classes.importExistingClasses(); }
}
