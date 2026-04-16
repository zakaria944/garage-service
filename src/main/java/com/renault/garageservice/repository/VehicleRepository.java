package com.renault.garageservice.repository;

import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.enums.FuelType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByGarageId(Long garageId);

    Page<Vehicle> findByGarageId(Long garageId, Pageable pageable);

    List<Vehicle> findByModelIgnoreCase(String model);

    Page<Vehicle> findByModelIgnoreCase(String model, Pageable pageable);

    List<Vehicle> findByFuelType(FuelType fuelType);

    List<Vehicle> findByGarageIdAndFuelType(Long garageId, FuelType fuelType);

    List<Vehicle> findByLicensePlate(String licensePlate);

    long countByGarageId(Long garageId);
}

