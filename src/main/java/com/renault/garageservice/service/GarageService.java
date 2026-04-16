package com.renault.garageservice.service;

import com.renault.garageservice.dto.GarageDTO;
import com.renault.garageservice.entity.Garage;
import com.renault.garageservice.exception.ResourceNotFoundException;
import com.renault.garageservice.repository.GarageRepository;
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
public class GarageService {
    private final GarageRepository garageRepository;

    public GarageDTO createGarage(GarageDTO garageDTO) {
        log.info("Creating garage with name: {}", garageDTO.getName());

        Garage garage = Garage.builder()
                .name(garageDTO.getName())
                .address(garageDTO.getAddress())
                .telephone(garageDTO.getTelephone())
                .email(garageDTO.getEmail())
                .horairesOuverture(garageDTO.getHorairesOuverture())
                .build();

        Garage savedGarage = garageRepository.save(garage);
        log.info("Garage created with ID: {}", savedGarage.getId());
        return convertToDTO(savedGarage);
    }

    public GarageDTO getGarageById(Long id) {
        log.info("Fetching garage with ID: {}", id);
        Garage garage = garageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Garage not found with ID: " + id));
        return convertToDTO(garage);
    }

    public Page<GarageDTO> getAllGarages(Pageable pageable) {
        log.info("Fetching all garages with pagination");
        Page<Garage> garages = garageRepository.findAll(pageable);
        List<GarageDTO> garageDTOs = garages.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(garageDTOs, pageable, garages.getTotalElements());
    }

    public GarageDTO updateGarage(Long id, GarageDTO garageDTO) {
        log.info("Updating garage with ID: {}", id);

        Garage garage = garageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Garage not found with ID: " + id));

        garage.setName(garageDTO.getName());
        garage.setAddress(garageDTO.getAddress());
        garage.setTelephone(garageDTO.getTelephone());
        garage.setEmail(garageDTO.getEmail());
        garage.setHorairesOuverture(garageDTO.getHorairesOuverture());

        Garage updatedGarage = garageRepository.save(garage);
        log.info("Garage updated with ID: {}", id);
        return convertToDTO(updatedGarage);
    }

    public void deleteGarage(Long id) {
        log.info("Deleting garage with ID: {}", id);

        if (!garageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Garage not found with ID: " + id);
        }

        garageRepository.deleteById(id);
        log.info("Garage deleted with ID: {}", id);
    }

    public List<GarageDTO> searchGaragesByName(String name) {
        log.info("Searching garages by name: {}", name);
        return garageRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GarageDTO> searchGaragesByCity(String city) {
        log.info("Searching garages by city: {}", city);
        return garageRepository.findByAddressContainingIgnoreCase(city).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GarageDTO> findGaragesByVehicleType(String fuelType) {
        log.info("Finding garages by vehicle fuel type: {}", fuelType);
        return garageRepository.findGaragesByVehicleFuelType(fuelType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<GarageDTO> findGaragesByAccessory(String accessoryName) {
        log.info("Finding garages by accessory name: {}", accessoryName);
        return garageRepository.findGaragesByAccessoryName(accessoryName).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private GarageDTO convertToDTO(Garage garage) {
        return GarageDTO.builder()
                .id(garage.getId())
                .name(garage.getName())
                .address(garage.getAddress())
                .telephone(garage.getTelephone())
                .email(garage.getEmail())
                .horairesOuverture(garage.getHorairesOuverture())
                .vehicleCount(garage.getVehicleCount())
                .createdAt(garage.getCreatedAt())
                .updatedAt(garage.getUpdatedAt())
                .build();
    }
}

