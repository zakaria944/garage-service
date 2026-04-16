package com.renault.garageservice;

import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.lifecycle.Startable;
import org.testcontainers.utility.DockerImageName;

import java.util.stream.Stream;

public class TestcontainersInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    static PostgreSQLContainer<?> postgres;
    static KafkaContainer kafka;
    static boolean dockerAvailable = false;

    static {
        try {
            postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));
            kafka = new KafkaContainer(
                    DockerImageName.parse("confluentinc/cp-kafka:7.5.0").asCompatibleSubstituteFor("apache/kafka")
            );
            Stream.of(postgres, kafka).parallel().forEach(Startable::start);
            dockerAvailable = true;
        } catch (Exception e) {
            // Docker not available, skip container startup
            dockerAvailable = false;
            System.out.println("Docker not available, using fallback test configuration");
        }
    }

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        if (dockerAvailable && postgres != null && kafka != null) {
            TestPropertyValues.of(
                    "spring.datasource.url=" + postgres.getJdbcUrl(),
                    "spring.datasource.username=" + postgres.getUsername(),
                    "spring.datasource.password=" + postgres.getPassword(),
                    "spring.kafka.bootstrap-servers=" + kafka.getBootstrapServers()
            ).applyTo(context.getEnvironment());
        } else {
            // Fallback configuration for testing without Docker
            TestPropertyValues.of(
                    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                    "spring.datasource.driverClassName=org.h2.Driver",
                    "spring.datasource.username=sa",
                    "spring.datasource.password=",
                    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                    "spring.jpa.hibernate.ddl-auto=create-drop",
                    "spring.kafka.bootstrap-servers=localhost:9092"
            ).applyTo(context.getEnvironment());
        }
    }
}

