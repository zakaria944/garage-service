package com.renault.garageservice.service;

import com.renault.garageservice.dto.GarageDTO;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.exception.ResourceNotFoundException;
import com.renault.garageservice.repository.GarageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GarageServiceTest {

    @Mock
    private GarageRepository garageRepository;

    @InjectMocks
    private GarageService garageService;

    private GarageDTO garageDTO;
    private Garage garage;

    @BeforeEach
    void setUp() {
        Map<DayOfWeek, String> hours = new HashMap<>();
        hours.put(DayOfWeek.MONDAY, "09:00-18:00");
        hours.put(DayOfWeek.TUESDAY, "09:00-18:00");

        garageDTO = GarageDTO.builder()
                .id(1L)
                .name("Garage Paris")
                .address("123 Rue de Paris, Paris")
                .telephone("+33123456789")
                .email("paris@garage.com")
                .horairesOuverture(hours)
                .build();

        garage = Garage.builder()
                .id(1L)
                .name("Garage Paris")
                .address("123 Rue de Paris, Paris")
                .telephone("+33123456789")
                .email("paris@garage.com")
                .horairesOuverture(hours)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .vehicles(new HashSet<>())
                .build();
    }

    @Test
    void testCreateGarage() {
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        GarageDTO result = garageService.createGarage(garageDTO);

        assertNotNull(result);
        assertEquals("Garage Paris", result.getName());
        verify(garageRepository, times(1)).save(any(Garage.class));
    }

    @Test
    void testGetGarageById() {
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));

        GarageDTO result = garageService.getGarageById(1L);

        assertNotNull(result);
        assertEquals("Garage Paris", result.getName());
        verify(garageRepository, times(1)).findById(1L);
    }

    @Test
    void testGetGarageByIdNotFound() {
        when(garageRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> garageService.getGarageById(999L));
    }

    @Test
    void testGetAllGarages() {
        List<Garage> garages = new ArrayList<>();
        garages.add(garage);
        Page<Garage> page = new PageImpl<>(garages, PageRequest.of(0, 20), 1);

        when(garageRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<GarageDTO> result = garageService.getAllGarages(PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(garageRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testUpdateGarage() {
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));
        when(garageRepository.save(any(Garage.class))).thenReturn(garage);

        garageDTO.setName("Garage Paris Updated");
        GarageDTO result = garageService.updateGarage(1L, garageDTO);

        assertNotNull(result);
        assertEquals("Garage Paris Updated", result.getName());
        verify(garageRepository, times(1)).findById(1L);
        verify(garageRepository, times(1)).save(any(Garage.class));
    }

    @Test
    void testDeleteGarage() {
        when(garageRepository.existsById(1L)).thenReturn(true);

        garageService.deleteGarage(1L);

        verify(garageRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteGarageNotFound() {
        when(garageRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> garageService.deleteGarage(999L));
    }

    @Test
    void testSearchGaragesByName() {
        List<Garage> garages = new ArrayList<>();
        garages.add(garage);

        when(garageRepository.findByNameContainingIgnoreCase("Paris")).thenReturn(garages);

        List<GarageDTO> result = garageService.searchGaragesByName("Paris");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Garage Paris", result.get(0).getName());
    }
}

