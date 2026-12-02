package com.terratrack.model;

import java.time.LocalDateTime;

/**
 * Records when a plant was watered and any notes entered for that event.
 */
public record WateringEvent(String eventId, String plantId, LocalDateTime wateredAt, String notes) {
    /** Returns the timestamp used to display and sort watering history. */
    public LocalDateTime getWateredAt() {
        return wateredAt;
    }
}
