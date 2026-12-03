package com.terratrack.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// Generates plant care recommendations based on species and weather.
public class PlantCareService {

 // Provides access to stored plant data.
 private final PlantRepository repository;

 // Stores plant care references by their care IDs.
 private final Map<String, String[]> references = new HashMap<>();

 // Initializes the service and loads plant care references.
 public PlantCareService(PlantRepository repository) {
  this.repository = repository;

  for (String[] row : repository.getCareReferences()) {
   if (row.length >= 11 && !row[0].isBlank()) {
    references.put(row[0].trim(), row);
   }
  }
 }

 // Generates a care recommendation for a plant.
 public CareRecommendation suggestCare(Plant plant, WeatherData weather) {
  String[] row = references.get(plant.careId());
  StringBuilder msg = new StringBuilder();

  if (row != null) {
   msg.append(row[1]).append("\n");
   msg.append(row[2]).append("\n\n");

   msg.append("Light: ").append(row[3]).append("\n");
   msg.append("Soil: ").append(row[4]).append("\n");
   msg.append("Watering: ").append(row[5]).append("\n");

   msg.append("Indoor temperature: ")
           .append(row[6]).append("-")
           .append(row[7]).append("°F\n");

   msg.append("Humidity preference: ")
           .append(row[8]).append("\n");

   msg.append("Pet safety: ")
           .append(row[9]).append("\n");

   if (!row[10].isBlank()) {
    msg.append("\nCare note: ").append(row[10]).append("\n");
   }

  } else {
   msg.append("Species-specific care information is unavailable.\n");
   msg.append("Check soil moisture before watering and monitor ");
   msg.append("the plant's condition.\n");
  }

  if (weather != null) {
   if (weather.isHot()) {
    msg.append("\nOutdoor weather is hot. ");
    msg.append("Check the plant's actual indoor conditions.\n");
   }

   if (weather.humidityPercent() < 35) {
    msg.append("\nOutdoor humidity is low. ");
    msg.append("Indoor humidity may differ.\n");
   }
  } else {
   msg.append("\nLive weather unavailable. ");
   msg.append("Use indoor conditions and soil checks.\n");
  }

  return new CareRecommendation(
          msg.toString().trim(),
          LocalDateTime.now()
  );
 }

 // Checks whether a report was created within the last 24 hours.
 public boolean isReportFresh(PlantConditionReport report) {
  return report.createdAt().isAfter(
          LocalDateTime.now().minusHours(24)
  );
 }
}