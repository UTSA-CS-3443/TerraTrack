package com.terratrack.model;

import java.time.LocalDateTime;

/**
 * Holds a weather observation in degrees Celsius, millimeters of rain, and percent humidity.
 */
public record WeatherData(double temperatureC, double rainfallMm, double humidityPercent,
                          LocalDateTime observedAt) {
    /** Returns whether the temperature meets the 32 °C threshold for hot weather. */
    public boolean isHot() {
        return temperatureC >= 32;
    }
}
