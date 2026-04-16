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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final GarageRepository garageRepository;
    private final GarageServiceKafkaProducer kafkaProducer;

    public VehicleDTO createVehicle(VehicleDTO vehicleDTO) {
        log.info("Creating vehicle: {} {} for garage ID: {}", vehicleDTO.getBrand(), vehicleDTO.getModel(), vehicleDTO.getGarageId());

        Garage garage = garageRepository.findById(vehicleDTO.getGarageId())
                .orElseThrow(() -> new ResourceNotFoundException("Garage not found with ID: " + vehicleDTO.getGarageId()));

        if (!garage.canAddMoreVehicles()) {
            throw new BusinessException("Garage has reached maximum vehicle capacity (50 vehicles)");
        }

        Vehicle vehicle = Vehicle.builder()
                .brand(vehicleDTO.getBrand())
                .model(vehicleDTO.getModel())
                .year(vehicleDTO.getYear())
                .fuelType(vehicleDTO.getFuelType())
                .licensePlate(vehicleDTO.getLicensePlate())
                .garage(garage)
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Publish event
        kafkaProducer.publishVehicleCreatedEvent(savedVehicle);

        log.info("Vehicle created with ID: {}", savedVehicle.getId());
        return convertToDTO(savedVehicle);
    }

    public VehicleDTO getVehicleById(Long id) {
        log.info("Fetching vehicle with ID: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        return convertToDTO(vehicle);
    }

    public Page<VehicleDTO> getAllVehicles(Pageable pageable) {
        log.info("Fetching all vehicles with pagination");
        Page<Vehicle> vehicles = vehicleRepository.findAll(pageable);
        List<VehicleDTO> vehicleDTOs = vehicles.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(vehicleDTOs, pageable, vehicles.getTotalElements());
    }

    public Page<VehicleDTO> getVehiclesByGarage(Long garageId, Pageable pageable) {
        log.info("Fetching vehicles for garage ID: {}", garageId);

        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException("Garage not found with ID: " + garageId);
        }

        Page<Vehicle> vehicles = vehicleRepository.findByGarageId(garageId, pageable);
        List<VehicleDTO> vehicleDTOs = vehicles.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(vehicleDTOs, pageable, vehicles.getTotalElements());
    }

    public Page<VehicleDTO> getVehiclesByModel(String model, Pageable pageable) {
        log.info("Fetching vehicles by model: {}", model);
        Page<Vehicle> vehicles = vehicleRepository.findByModelIgnoreCase(model, pageable);
        List<VehicleDTO> vehicleDTOs = vehicles.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(vehicleDTOs, pageable, vehicles.getTotalElements());
    }

    public List<VehicleDTO> getVehiclesByFuelType(FuelType fuelType) {
        log.info("Fetching vehicles by fuel type: {}", fuelType);
        return vehicleRepository.findByFuelType(fuelType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public VehicleDTO updateVehicle(Long id, VehicleDTO vehicleDTO) {
        log.info("Updating vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setBrand(vehicleDTO.getBrand());
        vehicle.setModel(vehicleDTO.getModel());
        vehicle.setYear(vehicleDTO.getYear());
        vehicle.setFuelType(vehicleDTO.getFuelType());
        vehicle.setLicensePlate(vehicleDTO.getLicensePlate());

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle updated with ID: {}", id);
        return convertToDTO(updatedVehicle);
    }

    public void deleteVehicle(Long id) {
        log.info("Deleting vehicle with ID: {}", id);

        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + id);
        }

        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted with ID: {}", id);
    }

    private VehicleDTO convertToDTO(Vehicle vehicle) {
        return VehicleDTO.builder()
                .id(vehicle.getId())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .fuelType(vehicle.getFuelType())
                .licensePlate(vehicle.getLicensePlate())
                .garageId(vehicle.getGarage().getId())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}

