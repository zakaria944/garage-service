package com.renault.garageservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.garageservice.TestcontainersConfiguration;
import com.renault.garageservice.TestcontainersInitializer;
import com.renault.garageservice.dto.VehicleDTO;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.enums.FuelType;
import com.renault.garageservice.exception.BusinessException;
import com.renault.garageservice.repository.GarageRepository;
import com.renault.garageservice.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@ContextConfiguration(initializers = TestcontainersInitializer.class)
@Import(TestcontainersConfiguration.class)
class VehicleIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private GarageRepository garageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Garage garage;
    private VehicleDTO vehicleDTO;

    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();
        garageRepository.deleteAll();

        garage = garageRepository.save(Garage.builder()
                .name("Test Garage")
                .address("123 Test Street")
                .telephone("+33123456789")
                .email("test@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        vehicleDTO = VehicleDTO.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .licensePlate("ABC-123")
                .garageId(garage.getId())
                .build();
    }

    @Test
    void testCreateVehicleEndpoint() throws Exception {
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicleDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.brand").value("Renault"));

        assertThat(vehicleRepository.findAll()).hasSize(1);
    }

    @Test
    void testGetVehicleByIdEndpoint() throws Exception {
        Vehicle vehicle = vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .licensePlate("ABC-123")
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        mockMvc.perform(get("/api/v1/vehicles/{id}", vehicle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Renault"));
    }

    @Test
    void testGetVehiclesByGarageEndpoint() throws Exception {
        vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        mockMvc.perform(get("/api/v1/vehicles/garage/{garageId}", garage.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(1));
    }

    @Test
    void testUpdateVehicleEndpoint() throws Exception {
        Vehicle vehicle = vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        vehicleDTO.setModel("Scenic");

        mockMvc.perform(put("/api/v1/vehicles/{id}", vehicle.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicleDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Scenic"));
    }

    @Test
    void testDeleteVehicleEndpoint() throws Exception {
        Vehicle vehicle = vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        mockMvc.perform(delete("/api/v1/vehicles/{id}", vehicle.getId()))
                .andExpect(status().isNoContent());

        assertThat(vehicleRepository.findAll()).isEmpty();
    }

    @Test
    void testGetVehiclesByModelEndpoint() throws Exception {
        vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        mockMvc.perform(get("/api/v1/vehicles/model/Clio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void testMaxVehiclesCapacityConstraint() throws Exception {
        // Create 50 vehicles
        for (int i = 0; i < 50; i++) {
            vehicleRepository.save(Vehicle.builder()
                    .brand("Renault")
                    .model("Model" + i)
                    .year(2023)
                    .fuelType(FuelType.DIESEL)
                    .garage(garage)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .accessories(new HashSet<>())
                    .build());
        }

        // Try to add 51st vehicle
        mockMvc.perform(post("/api/v1/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(vehicleDTO)))
                .andExpect(status().isBadRequest());
    }
}


