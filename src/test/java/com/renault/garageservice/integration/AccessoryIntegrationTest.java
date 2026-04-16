package com.renault.garageservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.garageservice.TestcontainersConfiguration;
import com.renault.garageservice.TestcontainersInitializer;
import com.renault.garageservice.dto.AccessoryDTO;
import com.renault.garageservice.entity.Accessory;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.enums.AccessoryType;
import com.renault.garageservice.enums.FuelType;
import com.renault.garageservice.repository.AccessoryRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@ContextConfiguration(initializers = TestcontainersInitializer.class)
@Import(TestcontainersConfiguration.class)
class AccessoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccessoryRepository accessoryRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private GarageRepository garageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Vehicle vehicle;
    private AccessoryDTO accessoryDTO;

    @BeforeEach
    void setUp() {
        accessoryRepository.deleteAll();
        vehicleRepository.deleteAll();
        garageRepository.deleteAll();

        Garage garage = garageRepository.save(Garage.builder()
                .name("Test Garage")
                .address("123 Test Street")
                .telephone("+33123456789")
                .email("test@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        vehicle = vehicleRepository.save(Vehicle.builder()
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build());

        accessoryDTO = AccessoryDTO.builder()
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicleId(vehicle.getId())
                .build();
    }

    @Test
    void testCreateAccessoryEndpoint() throws Exception {
        mockMvc.perform(post("/api/v1/accessories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(accessoryDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Sunroof"));

        assertThat(accessoryRepository.findAll()).hasSize(1);
    }

    @Test
    void testGetAccessoryByIdEndpoint() throws Exception {
        Accessory accessory = accessoryRepository.save(Accessory.builder()
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicle(vehicle)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/api/v1/accessories/{id}", accessory.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sunroof"));
    }

    @Test
    void testGetAccessoriesByVehicleEndpoint() throws Exception {
        accessoryRepository.save(Accessory.builder()
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicle(vehicle)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/api/v1/accessories/vehicle/{vehicleId}", vehicle.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testUpdateAccessoryEndpoint() throws Exception {
        Accessory accessory = accessoryRepository.save(Accessory.builder()
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicle(vehicle)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        accessoryDTO.setName("Panoramic Sunroof");

        mockMvc.perform(put("/api/v1/accessories/{id}", accessory.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(accessoryDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Panoramic Sunroof"));
    }

    @Test
    void testDeleteAccessoryEndpoint() throws Exception {
        Accessory accessory = accessoryRepository.save(Accessory.builder()
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicle(vehicle)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(delete("/api/v1/accessories/{id}", accessory.getId()))
                .andExpect(status().isNoContent());

        assertThat(accessoryRepository.findAll()).isEmpty();
    }
}


