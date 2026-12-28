package com.hireready;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HireReadyApplicationTests {

    @Test
    void contextLoadsAndSchemaInitializes() {
        // Verifies Spring context starts and all 13 JPA entities create valid tables.
    }
}
