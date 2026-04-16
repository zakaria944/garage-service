package com.renault.garageservice.service;

import com.renault.garageservice.dto.AccessoryDTO;
import com.renault.garageservice.entity.Accessory;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.enums.AccessoryType;
import com.renault.garageservice.enums.FuelType;
import com.renault.garageservice.exception.ResourceNotFoundException;
import com.renault.garageservice.repository.AccessoryRepository;
import com.renault.garageservice.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessoryServiceTest {

    @Mock
    private AccessoryRepository accessoryRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private AccessoryService accessoryService;

    private AccessoryDTO accessoryDTO;
    private Accessory accessory;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        Garage garage = Garage.builder()
                .id(1L)
                .name("Garage Paris")
                .address("123 Rue de Paris, Paris")
                .telephone("+33123456789")
                .email("paris@garage.com")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .vehicles(new HashSet<>())
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build();

        accessoryDTO = AccessoryDTO.builder()
                .id(1L)
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicleId(1L)
                .build();

        accessory = Accessory.builder()
                .id(1L)
                .name("Sunroof")
                .description("Panoramic sunroof")
                .price(BigDecimal.valueOf(500.00))
                .type(AccessoryType.COMFORT)
                .vehicle(vehicle)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateAccessory() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(accessoryRepository.save(any(Accessory.class))).thenReturn(accessory);

        AccessoryDTO result = accessoryService.createAccessory(accessoryDTO);

        assertNotNull(result);
        assertEquals("Sunroof", result.getName());
        verify(accessoryRepository, times(1)).save(any(Accessory.class));
    }

    @Test
    void testCreateAccessoryVehicleNotFound() {
        when(vehicleRepository.findById(999L)).thenReturn(Optional.empty());

        accessoryDTO.setVehicleId(999L);
        assertThrows(ResourceNotFoundException.class, () -> accessoryService.createAccessory(accessoryDTO));
    }

    @Test
    void testGetAccessoryById() {
        when(accessoryRepository.findById(1L)).thenReturn(Optional.of(accessory));

        AccessoryDTO result = accessoryService.getAccessoryById(1L);

        assertNotNull(result);
        assertEquals("Sunroof", result.getName());
        verify(accessoryRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAccessoryByIdNotFound() {
        when(accessoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> accessoryService.getAccessoryById(999L));
    }

    @Test
    void testGetAccessoriesByVehicle() {
        List<Accessory> accessories = new ArrayList<>();
        accessories.add(accessory);

        when(vehicleRepository.existsById(1L)).thenReturn(true);
        when(accessoryRepository.findByVehicleId(1L)).thenReturn(accessories);

        List<AccessoryDTO> result = accessoryService.getAccessoriesByVehicle(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sunroof", result.get(0).getName());
    }

    @Test
    void testGetAccessoriesByVehicleNotFound() {
        when(vehicleRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> accessoryService.getAccessoriesByVehicle(999L));
    }

    @Test
    void testUpdateAccessory() {
        when(accessoryRepository.findById(1L)).thenReturn(Optional.of(accessory));
        when(accessoryRepository.save(any(Accessory.class))).thenReturn(accessory);

        accessoryDTO.setName("Panoramic Sunroof");
        AccessoryDTO result = accessoryService.updateAccessory(1L, accessoryDTO);

        assertNotNull(result);
        verify(accessoryRepository, times(1)).findById(1L);
        verify(accessoryRepository, times(1)).save(any(Accessory.class));
    }

    @Test
    void testDeleteAccessory() {
        when(accessoryRepository.existsById(1L)).thenReturn(true);

        accessoryService.deleteAccessory(1L);

        verify(accessoryRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteAccessoryNotFound() {
        when(accessoryRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> accessoryService.deleteAccessory(999L));
    }
}

