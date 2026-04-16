package com.renault.garageservice.repository;

import com.renault.garageservice.entity.Garage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GarageRepository extends JpaRepository<Garage, Long> {
    Optional<Garage> findByEmail(String email);

    List<Garage> findByNameContainingIgnoreCase(String name);

    List<Garage> findByAddressContainingIgnoreCase(String address);

    @Query("SELECT g FROM Garage g WHERE g.id IN " +
           "(SELECT DISTINCT v.garage.id FROM Vehicle v WHERE v.fuelType = :fuelType)")
    List<Garage> findGaragesByVehicleFuelType(String fuelType);

    @Query("SELECT DISTINCT g FROM Garage g " +
           "JOIN g.vehicles v " +
           "JOIN v.accessories a " +
           "WHERE a.name ILIKE %:accessoryName%")
    List<Garage> findGaragesByAccessoryName(String accessoryName);
}

