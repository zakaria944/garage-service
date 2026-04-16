package com.renault.garageservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * Represents opening hours for a specific day
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpeningTime {
    private LocalTime startTime;
    private LocalTime endTime;

    public boolean isValid() {
        return startTime != null && endTime != null && startTime.isBefore(endTime);
    }
}

