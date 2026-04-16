package com.renault.garageservice.repository;

import com.renault.garageservice.entity.Accessory;
import com.renault.garageservice.enums.AccessoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessoryRepository extends JpaRepository<Accessory, Long> {
    List<Accessory> findByVehicleId(Long vehicleId);

    List<Accessory> findByType(AccessoryType type);

    List<Accessory> findByNameContainingIgnoreCase(String name);

    long countByVehicleId(Long vehicleId);
}

