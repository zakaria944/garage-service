package com.renault.garageservice.kafka;

import com.renault.garageservice.event.VehicleCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GarageServiceKafkaConsumer {

    @KafkaListener(topics = "vehicle-created", groupId = "garage-service-group")
    public void consumeVehicleCreatedEvent(VehicleCreatedEvent event) {
        log.info("Received vehicle created event - Vehicle ID: {}, Brand: {}, Model: {}, Garage ID: {}",
                event.getVehicleId(), event.getBrand(), event.getModel(), event.getGarageId());

        // Process the event - perform any business logic needed
        // This could include:
        // - Updating statistics/analytics
        // - Sending notifications
        // - Triggering other services
        // - Logging to audit trail

        log.info("Event processed successfully for vehicle ID: {}", event.getVehicleId());
    }
}

