package com.renault.garageservice.controller;

import com.renault.garageservice.dto.GarageDTO;
import com.renault.garageservice.service.GarageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/garages")
@RequiredArgsConstructor
@Slf4j
public class GarageController {
    private final GarageService garageService;

    @PostMapping
    public ResponseEntity<GarageDTO> createGarage(@Valid @RequestBody GarageDTO garageDTO) {
        log.info("REST request to create garage: {}", garageDTO.getName());
        GarageDTO createdGarage = garageService.createGarage(garageDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdGarage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GarageDTO> getGarageById(@PathVariable Long id) {
        log.info("REST request to get garage: {}", id);
        GarageDTO garage = garageService.getGarageById(id);
        return ResponseEntity.ok(garage);
    }

    @GetMapping
    public ResponseEntity<Page<GarageDTO>> getAllGarages(
            @PageableDefault(size = 20, page = 0, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("REST request to get all garages with pagination");
        Page<GarageDTO> garages = garageService.getAllGarages(pageable);
        return ResponseEntity.ok(garages);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GarageDTO> updateGarage(
            @PathVariable Long id,
            @Valid @RequestBody GarageDTO garageDTO) {
        log.info("REST request to update garage: {}", id);
        GarageDTO updatedGarage = garageService.updateGarage(id, garageDTO);
        return ResponseEntity.ok(updatedGarage);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarage(@PathVariable Long id) {
        log.info("REST request to delete garage: {}", id);
        garageService.deleteGarage(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/by-name")
    public ResponseEntity<List<GarageDTO>> searchGaragesByName(@RequestParam String name) {
        log.info("REST request to search garages by name: {}", name);
        List<GarageDTO> garages = garageService.searchGaragesByName(name);
        return ResponseEntity.ok(garages);
    }

    @GetMapping("/search/by-city")
    public ResponseEntity<List<GarageDTO>> searchGaragesByCity(@RequestParam String city) {
        log.info("REST request to search garages by city: {}", city);
        List<GarageDTO> garages = garageService.searchGaragesByCity(city);
        return ResponseEntity.ok(garages);
    }

    @GetMapping("/search/by-vehicle-type")
    public ResponseEntity<List<GarageDTO>> findGaragesByVehicleType(@RequestParam String fuelType) {
        log.info("REST request to find garages by vehicle fuel type: {}", fuelType);
        List<GarageDTO> garages = garageService.findGaragesByVehicleType(fuelType);
        return ResponseEntity.ok(garages);
    }

    @GetMapping("/search/by-accessory")
    public ResponseEntity<List<GarageDTO>> findGaragesByAccessory(@RequestParam String accessoryName) {
        log.info("REST request to find garages by accessory name: {}", accessoryName);
        List<GarageDTO> garages = garageService.findGaragesByAccessory(accessoryName);
        return ResponseEntity.ok(garages);
    }
}

