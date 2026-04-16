package com.renault.garageservice.service;

import com.renault.garageservice.dto.AccessoryDTO;
import com.renault.garageservice.entity.Accessory;
import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.exception.ResourceNotFoundException;
import com.renault.garageservice.repository.AccessoryRepository;
import com.renault.garageservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AccessoryService {
    private final AccessoryRepository accessoryRepository;
    private final VehicleRepository vehicleRepository;

    public AccessoryDTO createAccessory(AccessoryDTO accessoryDTO) {
        log.info("Creating accessory: {} for vehicle ID: {}", accessoryDTO.getName(), accessoryDTO.getVehicleId());

        Vehicle vehicle = vehicleRepository.findById(accessoryDTO.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + accessoryDTO.getVehicleId()));

        Accessory accessory = Accessory.builder()
                .name(accessoryDTO.getName())
                .description(accessoryDTO.getDescription())
                .price(accessoryDTO.getPrice())
                .type(accessoryDTO.getType())
                .vehicle(vehicle)
                .build();

        Accessory savedAccessory = accessoryRepository.save(accessory);
        log.info("Accessory created with ID: {}", savedAccessory.getId());
        return convertToDTO(savedAccessory);
    }

    public AccessoryDTO getAccessoryById(Long id) {
        log.info("Fetching accessory with ID: {}", id);
        Accessory accessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accessory not found with ID: " + id));
        return convertToDTO(accessory);
    }

    public List<AccessoryDTO> getAccessoriesByVehicle(Long vehicleId) {
        log.info("Fetching accessories for vehicle ID: {}", vehicleId);

        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + vehicleId);
        }

        return accessoryRepository.findByVehicleId(vehicleId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AccessoryDTO> getAllAccessories() {
        log.info("Fetching all accessories");
        return accessoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AccessoryDTO updateAccessory(Long id, AccessoryDTO accessoryDTO) {
        log.info("Updating accessory with ID: {}", id);

        Accessory accessory = accessoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accessory not found with ID: " + id));

        accessory.setName(accessoryDTO.getName());
        accessory.setDescription(accessoryDTO.getDescription());
        accessory.setPrice(accessoryDTO.getPrice());
        accessory.setType(accessoryDTO.getType());

        Accessory updatedAccessory = accessoryRepository.save(accessory);
        log.info("Accessory updated with ID: {}", id);
        return convertToDTO(updatedAccessory);
    }

    public void deleteAccessory(Long id) {
        log.info("Deleting accessory with ID: {}", id);

        if (!accessoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Accessory not found with ID: " + id);
        }

        accessoryRepository.deleteById(id);
        log.info("Accessory deleted with ID: {}", id);
    }

    private AccessoryDTO convertToDTO(Accessory accessory) {
        return AccessoryDTO.builder()
                .id(accessory.getId())
                .name(accessory.getName())
                .description(accessory.getDescription())
                .price(accessory.getPrice())
                .type(accessory.getType())
                .vehicleId(accessory.getVehicle().getId())
                .createdAt(accessory.getCreatedAt())
                .updatedAt(accessory.getUpdatedAt())
                .build();
    }
}

