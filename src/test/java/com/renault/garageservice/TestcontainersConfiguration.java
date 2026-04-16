package com.renault.garageservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    KafkaContainer kafkaContainer() {
        return TestcontainersInitializer.kafka;
    }

    @Bean
    PostgreSQLContainer postgresContainer() {
        return TestcontainersInitializer.postgres;
    }

}
