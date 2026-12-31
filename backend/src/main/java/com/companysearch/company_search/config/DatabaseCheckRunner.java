package com.companysearch.company_search.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseCheckRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseCheckRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM companies",
                Integer.class
        );

        System.out.println("==============================");
        System.out.println("DATABASE CONNECTION SUCCESSFUL");
        System.out.println("Total companies: " + count);
        System.out.println("==============================");
    }
}
