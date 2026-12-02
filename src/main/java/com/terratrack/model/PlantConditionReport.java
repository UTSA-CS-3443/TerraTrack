package com.terratrack.model;

import java.time.LocalDateTime;

// Represents a recorded report of a plant's condition.
public record PlantConditionReport(
        String reportId,           // Unique report identifier.
        String plantId,            // Associated plant identifier.
        String userId,             // Associated user identifier.
        String tags,               // Plant condition tags.
        String note,               // User's observations about the plant.
        String photoPath,          // File path to the report's photo.
        LocalDateTime createdAt,   // Date and time the report was created.
        String soilMoisture        // Recorded soil moisture condition.
) {

 // Returns a new report with an updated note.
 public PlantConditionReport editNote(String n) {
  return new PlantConditionReport(reportId, plantId, userId, tags,
          n, photoPath, createdAt, soilMoisture);
 }

 // Returns a formatted summary of the condition report.
 @Override
 public String toString() {
  return createdAt.toLocalDate() + " | " + tags + " | " + soilMoisture + " | " + note;
 }
}