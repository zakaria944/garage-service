package com.renault.garageservice.controller;

import com.renault.garageservice.dto.AccessoryDTO;
import com.renault.garageservice.service.AccessoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accessories")
@RequiredArgsConstructor
@Slf4j
public class AccessoryController {
    private final AccessoryService accessoryService;

    @PostMapping
    public ResponseEntity<AccessoryDTO> createAccessory(@Valid @RequestBody AccessoryDTO accessoryDTO) {
        log.info("REST request to create accessory: {}", accessoryDTO.getName());
        AccessoryDTO createdAccessory = accessoryService.createAccessory(accessoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccessory);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccessoryDTO> getAccessoryById(@PathVariable Long id) {
        log.info("REST request to get accessory: {}", id);
        AccessoryDTO accessory = accessoryService.getAccessoryById(id);
        return ResponseEntity.ok(accessory);
    }

    @GetMapping
    public ResponseEntity<List<AccessoryDTO>> getAllAccessories() {
        log.info("REST request to get all accessories");
        List<AccessoryDTO> accessories = accessoryService.getAllAccessories();
        return ResponseEntity.ok(accessories);
    }

    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<AccessoryDTO>> getAccessoriesByVehicle(@PathVariable Long vehicleId) {
        log.info("REST request to get accessories for vehicle: {}", vehicleId);
        List<AccessoryDTO> accessories = accessoryService.getAccessoriesByVehicle(vehicleId);
        return ResponseEntity.ok(accessories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccessoryDTO> updateAccessory(
            @PathVariable Long id,
            @Valid @RequestBody AccessoryDTO accessoryDTO) {
        log.info("REST request to update accessory: {}", id);
        AccessoryDTO updatedAccessory = accessoryService.updateAccessory(id, accessoryDTO);
        return ResponseEntity.ok(updatedAccessory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccessory(@PathVariable Long id) {
        log.info("REST request to delete accessory: {}", id);
        accessoryService.deleteAccessory(id);
        return ResponseEntity.noContent().build();
    }
}

