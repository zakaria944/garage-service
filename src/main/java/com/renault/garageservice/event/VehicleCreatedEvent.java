package com.renault.garageservice.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.renault.garageservice.enums.FuelType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleCreatedEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("vehicle_id")
    private Long vehicleId;

    @JsonProperty("brand")
    private String brand;

    @JsonProperty("model")
    private String model;

    @JsonProperty("year")
    private Integer year;

    @JsonProperty("fuel_type")
    private FuelType fuelType;

    @JsonProperty("license_plate")
    private String licensePlate;

    @JsonProperty("garage_id")
    private Long garageId;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("event_timestamp")
    private LocalDateTime eventTimestamp;
}

