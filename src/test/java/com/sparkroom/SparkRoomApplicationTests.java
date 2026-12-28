package com.sparkroom;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("dev")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sparkroom_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
class SparkRoomApplicationTests {

    @Test
    void contextLoadsAndFlywayValidatesSchema() {
        // Verifies Spring context, Security/WebSocket config, and Flyway V1__init_schema.sql boot cleanly
    }
}
