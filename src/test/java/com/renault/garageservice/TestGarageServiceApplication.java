package com.renault.garageservice;

import org.springframework.boot.SpringApplication;

public class TestGarageServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(GarageServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
