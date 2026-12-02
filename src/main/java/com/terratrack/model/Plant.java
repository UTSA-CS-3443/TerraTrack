package com.terratrack.model;

import java.time.LocalDateTime;

// Represents a user's plant and stores its profile information.
public record Plant(
        String plantId,
        String userId,
        String careId,
        String name,
        String sunlight,
        String placement,
        String notes,
        String photoPath) {

 // Updates the plant's profile while preserving its IDs and photo path.
 // Returns a new Plant object because records are immutable.
 public Plant updateProfile(String newName, String newSun,
                            String newPlace, String newNotes) {
  return new Plant(plantId, userId, careId, newName,
          newSun, newPlace, newNotes, photoPath);
 }

 // Retrieves the most recent watering date and time for this plant.
 public LocalDateTime getLastWatered(PlantRepository repo) {
  return repo.getWaterings(plantId).stream()
          .map(WateringEvent::wateredAt)
          .max(LocalDateTime::compareTo)
          .orElse(null); // Returns null if no watering events exist.
 }

 // Returns the plant's name and placement for display in the interface.
 @Override
 public String toString() {
  return name + "  •  " + placement;
 }
}