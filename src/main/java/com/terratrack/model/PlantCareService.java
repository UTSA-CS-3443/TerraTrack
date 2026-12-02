package com.terratrack.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Generates plant care recommendations based on species, watering history, and weather.
public class PlantCareService {

 // Provides access to stored plant data.
 private final PlantRepository repository;

 // Stores plant care references by their care IDs.
 private final Map<String, String[]> references = new HashMap<>();

 // Initializes the service and loads plant care references.
 public PlantCareService(PlantRepository repository) {
  this.repository = repository;

  // Read the offline catalog once when the service is created.
  for (String[] row : repository.getCareReferences()) {
   if (row.length >= 11 && !row[0].isBlank()) {
    references.put(row[0].trim(), row);
   }
  }
 }

 // Generates a personalized care recommendation for a plant.
 public CareRecommendation suggestCare(Plant plant, WeatherData weather) {
  String[] row = references.get(plant.careId());
  StringBuilder msg = new StringBuilder();

  if (row != null) {
   msg.append(row[1]).append(" (").append(row[2]).append("). ");
   msg.append("Light: ").append(row[3]).append(". ");
   msg.append("Soil: ").append(row[4]).append(". ");
   msg.append("Watering: ").append(row[5]).append(". ");
   msg.append("Typical indoor temperature: ")
           .append(row[6]).append("-").append(row[7]).append("°F. ");
   msg.append("Humidity preference: ").append(row[8]).append(". ");
   msg.append("Pet safety: ").append(row[9]).append(". ");

   if (!row[10].isBlank()) {
    msg.append("Care note: ").append(row[10]).append(". ");
   }
  } else {
   msg.append("Species-specific care information is unavailable. ")
           .append("Check soil moisture before watering and monitor the plant's condition. ");
  }

  LocalDateTime last = plant.getLastWatered(repository);

  if (last == null) {
   msg.append("No watering has been recorded yet. ");
  } else {
   msg.append("Last watered ").append(last.toLocalDate()).append(". ");
  }

  if (weather != null) {
   if (weather.isHot()) {
    msg.append("Outdoor weather is hot; check the plant's actual indoor conditions. ");
   }

   if (weather.humidityPercent() < 35) {
    msg.append("Outdoor humidity is low; indoor humidity may differ. ");
   }
  } else {
   msg.append("Live weather unavailable; use indoor conditions and soil checks. ");
  }

  return new CareRecommendation(msg.toString().trim(), LocalDateTime.now());
 }

 // Checks whether a condition report was created within the last 24 hours.
 public boolean isReportFresh(PlantConditionReport report) {
  return report.createdAt().isAfter(LocalDateTime.now().minusHours(24));
 }
}