package com.terratrack.model;

import java.util.List;

// Defines the operations for managing stored application data.
public interface PlantRepository {

 // Saves or updates a plant.
 void savePlant(Plant plant);

 // Retrieves all plants belonging to a specific user.
 List<Plant> findPlants(String userId);

 // Deletes a plant using its ID.
 void deletePlant(String plantId);

 // Saves or updates a plant condition report.
 void saveReport(PlantConditionReport report);

 // Retrieves all condition reports for a specific plant.
 List<PlantConditionReport> getReports(String plantId);

 // Deletes a condition report using its ID.
 void deleteReport(String reportId);

 // Saves a plant watering event.
 void saveWatering(WateringEvent event);

 // Retrieves the watering history of a specific plant.
 List<WateringEvent> getWaterings(String plantId);

 // Retrieves all registered users.
 List<User> getUsers();

 // Saves or updates a user's account information.
 void saveUser(User user);

 // Retrieves plant care reference data.
 List<String[]> getCareReferences();
}