package com.renault.garageservice.dto;

import com.renault.garageservice.enums.AccessoryType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessoryDTO {
    private Long id;

    @NotBlank(message = "Accessory name is mandatory")
    private String name;

    private String description;

    @NotNull(message = "Price is mandatory")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Accessory type is mandatory")
    private AccessoryType type;

    @NotNull(message = "Vehicle ID is mandatory")
    private Long vehicleId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

