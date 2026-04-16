package com.renault.garageservice.service;

import com.renault.garageservice.dto.VehicleDTO;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.enums.FuelType;
import com.renault.garageservice.exception.BusinessException;
import com.renault.garageservice.exception.ResourceNotFoundException;
import com.renault.garageservice.kafka.GarageServiceKafkaProducer;
import com.renault.garageservice.repository.GarageRepository;
import com.renault.garageservice.repository.VehicleRepository;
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

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private GarageRepository garageRepository;

    @Mock
    private GarageServiceKafkaProducer kafkaProducer;

    @InjectMocks
    private VehicleService vehicleService;

    private VehicleDTO vehicleDTO;
    private Vehicle vehicle;
    private Garage garage;

    @BeforeEach
    void setUp() {
        garage = Garage.builder()
                .id(1L)
                .name("Garage Paris")
                .address("123 Rue de Paris, Paris")
                .telephone("+33123456789")
                .email("paris@garage.com")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .vehicles(new HashSet<>())
                .build();

        vehicleDTO = VehicleDTO.builder()
                .id(1L)
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .licensePlate("ABC-123")
                .garageId(1L)
                .build();

        vehicle = Vehicle.builder()
                .id(1L)
                .brand("Renault")
                .model("Clio")
                .year(2023)
                .fuelType(FuelType.DIESEL)
                .licensePlate("ABC-123")
                .garage(garage)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .accessories(new HashSet<>())
                .build();
    }

    @Test
    void testCreateVehicle() {
        when(garageRepository.findById(1L)).thenReturn(Optional.of(garage));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        VehicleDTO result = vehicleService.createVehicle(vehicleDTO);

        assertNotNull(result);
        assertEquals("Renault", result.getBrand());
        assertEquals("Clio", result.getModel());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        verify(kafkaProducer, times(1)).publishVehicleCreatedEvent(any(Vehicle.class));
    }

    @Test
    void testCreateVehicleGarageNotFound() {
        when(garageRepository.findById(999L)).thenReturn(Optional.empty());

        vehicleDTO.setGarageId(999L);
        assertThrows(ResourceNotFoundException.class, () -> vehicleService.createVehicle(vehicleDTO));
    }

    @Test
    void testCreateVehicleGarageFull() {
        Garage fullGarage = Garage.builder()
                .id(1L)
                .name("Full Garage")
                .vehicles(createVehiclesSet(50))
                .build();

        when(garageRepository.findById(1L)).thenReturn(Optional.of(fullGarage));

        assertThrows(BusinessException.class, () -> vehicleService.createVehicle(vehicleDTO));
    }

    @Test
    void testGetVehicleById() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        VehicleDTO result = vehicleService.getVehicleById(1L);

        assertNotNull(result);
        assertEquals("Renault", result.getBrand());
        verify(vehicleRepository, times(1)).findById(1L);
    }

    @Test
    void testGetVehicleByIdNotFound() {
        when(vehicleRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehicleService.getVehicleById(999L));
    }

    @Test
    void testGetVehiclesByGarage() {
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(vehicle);
        Page<Vehicle> page = new PageImpl<>(vehicles, PageRequest.of(0, 20), 1);

        when(garageRepository.existsById(1L)).thenReturn(true);
        when(vehicleRepository.findByGarageId(1L, PageRequest.of(0, 20))).thenReturn(page);

        Page<VehicleDTO> result = vehicleService.getVehiclesByGarage(1L, PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testGetVehiclesByModel() {
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(vehicle);
        Page<Vehicle> page = new PageImpl<>(vehicles, PageRequest.of(0, 20), 1);

        when(vehicleRepository.findByModelIgnoreCase("Clio", PageRequest.of(0, 20))).thenReturn(page);

        Page<VehicleDTO> result = vehicleService.getVehiclesByModel("Clio", PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testUpdateVehicle() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        VehicleDTO result = vehicleService.updateVehicle(1L, vehicleDTO);

        assertNotNull(result);
        verify(vehicleRepository, times(1)).findById(1L);
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    void testDeleteVehicle() {
        when(vehicleRepository.existsById(1L)).thenReturn(true);

        vehicleService.deleteVehicle(1L);

        verify(vehicleRepository, times(1)).deleteById(1L);
    }

    private Set<Vehicle> createVehiclesSet(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> Vehicle.builder()
                        .id((long) i)
                        .brand("Brand" + i)
                        .model("Model" + i)
                        .year(2020 + i)
                        .fuelType(FuelType.DIESEL)
                        .garage(garage)
                        .build())
                .collect(Collectors.toSet());
    }
}

