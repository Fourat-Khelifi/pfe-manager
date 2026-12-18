package com.example.pfemanager.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SujetPfeStatusSchemaMigration implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public SujetPfeStatusSchemaMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbcTemplate.execute("ALTER TABLE sujets_pfe DROP CONSTRAINT IF EXISTS sujets_pfe_statut_check");
        jdbcTemplate.execute("""
                ALTER TABLE sujets_pfe
                ADD CONSTRAINT sujets_pfe_statut_check
                CHECK (statut IN (
                    'EN_ATTENTE_CONFIRMATION',
                    'DEPOSE',
                    'VALIDE',
                    'ENCADRE',
                    'SOUTENANCE_PLANIFIEE',
                    'SOUTENU'
                ))
                """);
    }
}
