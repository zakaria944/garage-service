package com.renault.garageservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renault.garageservice.TestcontainersConfiguration;
import com.renault.garageservice.TestcontainersInitializer;
import com.renault.garageservice.dto.GarageDTO;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.repository.GarageRepository;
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

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@ContextConfiguration(initializers = TestcontainersInitializer.class)
@Import(TestcontainersConfiguration.class)
class GarageIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GarageRepository garageRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private GarageDTO garageDTO;

    @BeforeEach
    void setUp() {
        garageRepository.deleteAll();

        Map<DayOfWeek, String> hours = new HashMap<>();
        hours.put(DayOfWeek.MONDAY, "09:00-18:00");
        hours.put(DayOfWeek.TUESDAY, "09:00-18:00");
        hours.put(DayOfWeek.WEDNESDAY, "09:00-18:00");
        hours.put(DayOfWeek.THURSDAY, "09:00-18:00");
        hours.put(DayOfWeek.FRIDAY, "09:00-18:00");
        hours.put(DayOfWeek.SATURDAY, "10:00-16:00");

        garageDTO = GarageDTO.builder()
                .name("Garage Integration Test")
                .address("123 Test Street, Test City")
                .telephone("+33123456789")
                .email("integration@test.com")
                .horairesOuverture(hours)
                .build();
    }

    @Test
    void testCreateGarageEndpoint() throws Exception {
        mockMvc.perform(post("/api/v1/garages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(garageDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Garage Integration Test"));

        assertThat(garageRepository.findAll()).hasSize(1);
    }

    @Test
    void testGetGarageByIdEndpoint() throws Exception {
        Garage garage = garageRepository.save(Garage.builder()
                .name("Test Garage")
                .address("123 Street")
                .telephone("+33123456789")
                .email("test@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/api/v1/garages/{id}", garage.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(garage.getId()))
                .andExpect(jsonPath("$.name").value("Test Garage"));
    }

    @Test
    void testGetAllGaragesEndpoint() throws Exception {
        garageRepository.save(Garage.builder()
                .name("Garage 1")
                .address("Address 1")
                .telephone("+33123456789")
                .email("garage1@test.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        garageRepository.save(Garage.builder()
                .name("Garage 2")
                .address("Address 2")
                .telephone("+33123456788")
                .email("garage2@test.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/api/v1/garages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void testUpdateGarageEndpoint() throws Exception {
        Garage garage = garageRepository.save(Garage.builder()
                .name("Original Name")
                .address("123 Street")
                .telephone("+33123456789")
                .email("test@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        garageDTO.setName("Updated Name");

        mockMvc.perform(put("/api/v1/garages/{id}", garage.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(garageDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"));
    }

    @Test
    void testDeleteGarageEndpoint() throws Exception {
        Garage garage = garageRepository.save(Garage.builder()
                .name("Garage to Delete")
                .address("123 Street")
                .telephone("+33123456789")
                .email("delete@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(delete("/api/v1/garages/{id}", garage.getId()))
                .andExpect(status().isNoContent());

        assertThat(garageRepository.findAll()).isEmpty();
    }

    @Test
    void testSearchGaragesByNameEndpoint() throws Exception {
        garageRepository.save(Garage.builder()
                .name("Garage Paris")
                .address("123 Street")
                .telephone("+33123456789")
                .email("paris@garage.com")
                .horairesOuverture(new HashMap<>())
                .vehicles(new HashSet<>())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/api/v1/garages/search/by-name")
                .param("name", "Paris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Garage Paris"));
    }
}



