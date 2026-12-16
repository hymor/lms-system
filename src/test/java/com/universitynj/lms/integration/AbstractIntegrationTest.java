package com.universitynj.lms.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.NoOpResponseErrorHandler;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@Import(AbstractIntegrationTest.ContainerConfiguration.class)
public abstract class AbstractIntegrationTest {

    @LocalServerPort
    protected int port;

    protected RestTemplate restTemplate;

    protected String baseUrl;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpHttpClient() {
        restTemplate = new RestTemplate();
        restTemplate.setErrorHandler(new NoOpResponseErrorHandler());

        baseUrl = "http://localhost:" + port + "/api/v1";
    }

    @AfterEach
    void cleanDatabase() {
        jdbcTemplate.execute("""
            TRUNCATE TABLE
                timetable,
                student_groups,
                group_courses,
                courses,
                students,
                groups,
                teachers
            RESTART IDENTITY CASCADE
            """);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ContainerConfiguration {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgresContainer() {
            return new PostgreSQLContainer("postgres:17")
                    .withDatabaseName("lms_test")
                    .withUsername("test")
                    .withPassword("test");
        }
    }
}