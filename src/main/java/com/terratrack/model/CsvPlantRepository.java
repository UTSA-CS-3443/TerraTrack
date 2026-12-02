package com.terratrack.model;

import org.apache.commons.csv.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
import java.util.*;

// Manages application data using CSV files.
public class CsvPlantRepository implements PlantRepository {

 // Directory containing the CSV data files.
 private final Path dataDirectory = Paths.get(System.getProperty("terratrack.data", "data"));

 // Column headers for each CSV file.
 private static final String[]
         USERS = {"user_id", "username", "password_hash"},
         PLANTS = {"plant_id", "user_id", "care_id", "name", "sunlight", "placement", "notes", "photo_path"},
         REPORTS = {"report_id", "plant_id", "user_id", "tags", "note", "photo_path", "created_at", "soil_moisture"},
         WATERINGS = {"event_id", "plant_id", "watered_at", "notes"};

 // Creates the data directory and initializes the required CSV files.
 public CsvPlantRepository() {
  try {
   Files.createDirectories(dataDirectory);
   init("users.csv", USERS);
   init("plants.csv", PLANTS);
   init("plant_condition_reports.csv", REPORTS);
   init("watering_events.csv", WATERINGS);
  } catch (IOException e) {
   throw new UncheckedIOException(e);
  }
 }

 // Creates a CSV file with headers if it does not exist.
 private void init(String f, String[] h) throws IOException {
  Path file = dataDirectory.resolve(f);
  if (!Files.exists(file))
   write(f, h, new ArrayList<>());
 }

 // Reads CSV records and returns them as a list of string arrays.
 private synchronized List<String[]> read(String f) {
  try (Reader reader = Files.newBufferedReader(dataDirectory.resolve(f))) {
   List<String[]> out = new ArrayList<>();
   CSVParser parser = CSVFormat.DEFAULT.builder()
           .setHeader()
           .setSkipHeaderRecord(true)
           .build()
           .parse(reader);

   for (CSVRecord row : parser) {
    String[] arr = new String[row.size()];
    for (int i = 0; i < arr.length; i++)
     arr[i] = row.get(i);
    out.add(arr);
   }

   return out;
  } catch (IOException e) {
   throw new UncheckedIOException(e);
  }
 }

 // Writes CSV headers and records using a temporary file.
 private synchronized void write(String f, String[] header, List<String[]> rows) {
  try {
   Path target = dataDirectory.resolve(f),
           temp = Files.createTempFile(dataDirectory, "tt-", ".csv");

   try (Writer w = Files.newBufferedWriter(temp);
        CSVPrinter csv = new CSVPrinter(w, CSVFormat.DEFAULT)) {

    csv.printRecord((Object[]) header);

    for (String[] row : rows)
     csv.printRecord((Object[]) row);
   }

   try {
    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE);
   } catch (AtomicMoveNotSupportedException ex) {
    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
   }

  } catch (IOException e) {
   throw new UncheckedIOException(e);
  }
 }

 // Adds a new record or updates an existing record with the same ID.
 private synchronized void upsert(String f, String[] header, String[] item) {
  List<String[]> rows = read(f);
  rows.removeIf(r -> r[0].equals(item[0]));
  rows.add(item);
  write(f, header, rows);
 }

 // Removes CSV records that match the specified condition.
 private synchronized void remove(String f, String[] header,
                                  java.util.function.Predicate<String[]> predicate) {
  List<String[]> rows = read(f);
  rows.removeIf(predicate);
  write(f, header, rows);
 }

 // Saves or updates a plant's information.
 public void savePlant(Plant p) {
  upsert("plants.csv", PLANTS, new String[]{
          p.plantId(),
          p.userId(),
          p.careId(),
          p.name(),
          p.sunlight(),
          p.placement(),
          p.notes(),
          p.photoPath()
  });
 }

 // Retrieves all plants belonging to a specific user.
 public List<Plant> findPlants(String userId) {
  return read("plants.csv").stream()
          .filter(x -> x[1].equals(userId))
          .map(x -> new Plant(x[0], x[1], x[2], x[3], x[4], x[5], x[6], x[7]))
          .toList();
 }

 // Deletes a plant and its associated reports and watering events.
 public synchronized void deletePlant(String id) {
  remove("plants.csv", PLANTS, x -> x[0].equals(id));
  remove("plant_condition_reports.csv", REPORTS, x -> x[1].equals(id));
  remove("watering_events.csv", WATERINGS, x -> x[1].equals(id));
 }

 // Saves or updates a plant condition report.
 public void saveReport(PlantConditionReport r) {
  upsert("plant_condition_reports.csv", REPORTS, new String[]{
          r.reportId(),
          r.plantId(),
          r.userId(),
          r.tags(),
          r.note(),
          r.photoPath(),
          r.createdAt().toString(),
          r.soilMoisture()
  });
 }

 // Retrieves a plant's condition reports from newest to oldest.
 public List<PlantConditionReport> getReports(String id) {
  return read("plant_condition_reports.csv").stream()
          .filter(x -> x[1].equals(id))
          .map(x -> new PlantConditionReport(x[0], x[1], x[2], x[3],
                  x[4], x[5], LocalDateTime.parse(x[6]), x[7]))
          .sorted(Comparator.comparing(PlantConditionReport::createdAt).reversed())
          .toList();
 }

 // Deletes a condition report using its ID.
 public void deleteReport(String id) {
  remove("plant_condition_reports.csv", REPORTS, x -> x[0].equals(id));
 }

 // Saves or updates a watering event.
 public void saveWatering(WateringEvent w) {
  upsert("watering_events.csv", WATERINGS, new String[]{
          w.eventId(),
          w.plantId(),
          w.wateredAt().toString(),
          w.notes()
  });
 }

 // Retrieves a plant's watering history from newest to oldest.
 public List<WateringEvent> getWaterings(String id) {
  return read("watering_events.csv").stream()
          .filter(x -> x[1].equals(id))
          .map(x -> new WateringEvent(x[0], x[1], LocalDateTime.parse(x[2]), x[3]))
          .sorted(Comparator.comparing(WateringEvent::wateredAt).reversed())
          .toList();
 }

 // Retrieves all registered users.
 public List<User> getUsers() {
  return read("users.csv").stream()
          .map(x -> new User(x[0], x[1], x[2]))
          .toList();
 }

 // Saves or updates a user's account information.
 public void saveUser(User u) {
  upsert("users.csv", USERS, new String[]{
          u.userId(),
          u.username(),
          u.passwordHash()
  });
 }

 // Retrieves plant care reference data.
 public List<String[]> getCareReferences() {
  return read("plant_care_reference.csv");
 }
}