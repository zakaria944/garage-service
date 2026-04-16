package com.renault.garageservice.kafka;

import com.renault.garageservice.entity.Vehicle;
import com.renault.garageservice.event.VehicleCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class GarageServiceKafkaProducer {
    private final KafkaTemplate<String, VehicleCreatedEvent> kafkaTemplate;

    public void publishVehicleCreatedEvent(Vehicle vehicle) {
        VehicleCreatedEvent event = VehicleCreatedEvent.builder()
                .vehicleId(vehicle.getId())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .fuelType(vehicle.getFuelType())
                .licensePlate(vehicle.getLicensePlate())
                .garageId(vehicle.getGarage().getId())
                .createdAt(vehicle.getCreatedAt())
                .eventTimestamp(LocalDateTime.now())
                .build();

        log.info("Publishing vehicle created event for vehicle ID: {} to topic: vehicle-created", vehicle.getId());
        kafkaTemplate.send("vehicle-created", String.valueOf(vehicle.getId()), event);
    }
}

