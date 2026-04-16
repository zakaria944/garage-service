package com.renault.garageservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Conditional(DockerAvailableCondition.class)
    KafkaContainer kafkaContainer() {
        return TestcontainersInitializer.kafka;
    }

    @Bean
    @Conditional(DockerAvailableCondition.class)
    PostgreSQLContainer postgresContainer() {
        return TestcontainersInitializer.postgres;
    }

    public static class DockerAvailableCondition implements org.springframework.context.annotation.Condition {
        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            return TestcontainersInitializer.dockerAvailable;
        }
    }
}
