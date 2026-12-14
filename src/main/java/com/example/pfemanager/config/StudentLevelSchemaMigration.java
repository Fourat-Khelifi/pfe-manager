package com.example.pfemanager.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StudentLevelSchemaMigration implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public StudentLevelSchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> constraints = jdbcTemplate.queryForList("""
                SELECT pg_get_constraintdef(oid)
                FROM pg_constraint
                WHERE conrelid = 'students'::regclass
                  AND conname = 'students_niveau_check'
                """, String.class);
        if (constraints.isEmpty() || constraints.get(0).contains("'INGENIEUR'")) {
            return;
        }

        jdbcTemplate.execute("ALTER TABLE students DROP CONSTRAINT IF EXISTS students_niveau_check");
        jdbcTemplate.execute("""
                ALTER TABLE students
                ADD CONSTRAINT students_niveau_check
                CHECK (niveau IS NULL OR niveau IN ('LICENCE', 'INGENIEUR', 'TERMINALE_INGENIEUR'))
                """);
    }
}
