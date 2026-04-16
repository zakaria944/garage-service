package com.renault.garageservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

@ContextConfiguration(initializers = TestcontainersInitializer.class)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class GarageServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
