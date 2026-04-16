package com.renault.garageservice.dto;

import com.renault.garageservice.enums.FuelType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDTO {
    private Long id;

    @NotBlank(message = "Brand is mandatory")
    private String brand;

    @NotBlank(message = "Model is mandatory")
    private String model;

    @NotNull(message = "Year is mandatory")
    @Min(value = 1900, message = "Year must be greater than 1900")
    private Integer year;

    @NotNull(message = "Fuel type is mandatory")
    private FuelType fuelType;

    private String licensePlate;

    @NotNull(message = "Garage ID is mandatory")
    private Long garageId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

