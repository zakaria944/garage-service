package com.renault.garageservice.controller;

import com.renault.garageservice.dto.VehicleDTO;
import com.renault.garageservice.enums.FuelType;
import com.renault.garageservice.service.VehicleService;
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
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
@Slf4j
public class VehicleController {
    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleDTO> createVehicle(@Valid @RequestBody VehicleDTO vehicleDTO) {
        log.info("REST request to create vehicle: {} {}", vehicleDTO.getBrand(), vehicleDTO.getModel());
        VehicleDTO createdVehicle = vehicleService.createVehicle(vehicleDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdVehicle);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleDTO> getVehicleById(@PathVariable Long id) {
        log.info("REST request to get vehicle: {}", id);
        VehicleDTO vehicle = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(vehicle);
    }

    @GetMapping
    public ResponseEntity<Page<VehicleDTO>> getAllVehicles(
            @PageableDefault(size = 20, page = 0, sort = "brand", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("REST request to get all vehicles with pagination");
        Page<VehicleDTO> vehicles = vehicleService.getAllVehicles(pageable);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/garage/{garageId}")
    public ResponseEntity<Page<VehicleDTO>> getVehiclesByGarage(
            @PathVariable Long garageId,
            @PageableDefault(size = 20, page = 0, sort = "brand", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("REST request to get vehicles for garage: {}", garageId);
        Page<VehicleDTO> vehicles = vehicleService.getVehiclesByGarage(garageId, pageable);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/model/{model}")
    public ResponseEntity<Page<VehicleDTO>> getVehiclesByModel(
            @PathVariable String model,
            @PageableDefault(size = 20, page = 0, sort = "brand", direction = Sort.Direction.ASC) Pageable pageable) {
        log.info("REST request to get vehicles by model: {}", model);
        Page<VehicleDTO> vehicles = vehicleService.getVehiclesByModel(model, pageable);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/fuel-type/{fuelType}")
    public ResponseEntity<List<VehicleDTO>> getVehiclesByFuelType(@PathVariable FuelType fuelType) {
        log.info("REST request to get vehicles by fuel type: {}", fuelType);
        List<VehicleDTO> vehicles = vehicleService.getVehiclesByFuelType(fuelType);
        return ResponseEntity.ok(vehicles);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleDTO> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleDTO vehicleDTO) {
        log.info("REST request to update vehicle: {}", id);
        VehicleDTO updatedVehicle = vehicleService.updateVehicle(id, vehicleDTO);
        return ResponseEntity.ok(updatedVehicle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable Long id) {
        log.info("REST request to delete vehicle: {}", id);
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}

