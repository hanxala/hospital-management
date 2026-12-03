package com.hospital.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Seeds initial sample data from seed-data.sql only if the database is empty,
 * ensuring persisted user records are preserved across application restarts.
 */
@Component
public class DatabaseSeedInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeedInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    public DatabaseSeedInitializer(JdbcTemplate jdbcTemplate, DataSource dataSource) {
        this.jdbcTemplate = jdbcTemplate;
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer doctorCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM doctors", Integer.class);
        if (doctorCount != null && doctorCount == 0) {
            log.info("Empty database detected — seeding initial sample records from seed-data.sql");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("seed-data.sql"));
            populator.execute(dataSource);
        } else {
            log.info("Existing database records detected ({} doctors) — skipping seed script", doctorCount);
        }
    }
}
