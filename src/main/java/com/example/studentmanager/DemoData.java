package com.example.studentmanager;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.repository.StudentRepository;

@Component
@org.springframework.core.annotation.Order(0)
@ConditionalOnProperty(name = "app.demo.seed", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private final StudentRepository repository;
    private final JdbcTemplate jdbc;

    public DemoData(StudentRepository repository, JdbcTemplate jdbc) {
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        jdbc.execute("CREATE TABLE IF NOT EXISTS demo_seed (id INT PRIMARY KEY)");
        if (jdbc.queryForObject("SELECT COUNT(*) FROM demo_seed WHERE id = 4", Integer.class) > 0) return;
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new Student("SV001", "Nguyễn Văn An", "sv001@example.com", "0900000001", "C2024A"),
                new Student("SV002", "Trần Thị Bình", "sv002@example.com", "0900000002", "C2024A"),
                new Student("SV003", "Lê Minh Châu", "sv003@example.com", "0900000003", "C2024A"),
                new Student("SV004", "Phạm Minh Dũng", "sv004@example.com", "0900000004", "C2024A"),
                new Student("SV005", "Hoàng Thị Em", "sv005@example.com", "0900000005", "C2024B"),
                new Student("SV006", "Võ Quốc Huy", "sv006@example.com", "0900000006", "C2024B"),
                new Student("SV007", "Đặng Nhật Anh", "sv007@example.com", "0900000007", "C2024B"),
                new Student("SV008", "Bùi Thảo Hân", "sv008@example.com", "0900000008", "C2024B"),
                new Student("SV009", "Đỗ Gia Khánh", "sv009@example.com", "0900000009", "C2024C"),
                new Student("SV010", "Phan Ngọc Linh", "sv010@example.com", "0900000010", "C2024C"),
                new Student("SV011", "Nguyễn Minh Quân", "sv011@example.com", "0900000011", "C2024C"),
                new Student("SV012", "Trần Thu Trang", "sv012@example.com", "0900000012", "C2024C")
            ));
        }
        jdbc.update("INSERT INTO demo_seed (id) VALUES (4)");
    }
}
