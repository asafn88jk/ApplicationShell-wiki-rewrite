package com.leumitdb;

import com.leumitdb.testsupport.SemanticTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@org.springframework.context.annotation.Import(SemanticTestConfiguration.class)
class LeumitDbApplicationSmokeTest {

    @Test
    void contextLoads() {
        // Spring context smoke test for the backend scaffold.
    }
}
