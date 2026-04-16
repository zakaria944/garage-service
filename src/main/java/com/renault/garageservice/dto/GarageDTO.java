package com.renault.garageservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GarageDTO {
    private Long id;

    @NotBlank(message = "Garage name is mandatory")
    private String name;

    @NotBlank(message = "Address is mandatory")
    private String address;

    @NotBlank(message = "Telephone is mandatory")
    @Pattern(regexp = "^[0-9+\\-\\s()]{10,}$", message = "Invalid telephone format")
    private String telephone;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;

    private Map<DayOfWeek, String> horairesOuverture;

    private Integer vehicleCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

