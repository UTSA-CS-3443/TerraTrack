package com.terratrack.controller;

import com.terratrack.MainApp;
import com.terratrack.model.*;
import com.terratrack.util.WeatherClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PlantController {

 private static final String CUSTOM_PREFIX = "custom:";
 private static final int MAX_SUGGESTIONS = 10;

 @FXML private Label heading;
 @FXML private Label lastWatered;
 @FXML private Label recommendation;
 @FXML private Label weatherStatus;

 @FXML private TextField name;
 @FXML private TextField placement;
 @FXML private TextField speciesInput;
 @FXML private ComboBox<String> sunlight;
 @FXML private TextArea notes;
 @FXML private ListView<WateringEvent> waterings;
 @FXML private ListView<PlantConditionReport> reports;

 private final PlantCareService careService = new PlantCareService(MainApp.repository);
 private final Map<String, String> speciesIds = new LinkedHashMap<>();
 private final ContextMenu speciesSuggestions = new ContextMenu();
 private WeatherData weather;

 // Initializes form fields, loads plant data if editing, and starts weather fetch
 @FXML
 private void initialize() {
  DateTimeFormatter formatter =
          DateTimeFormatter.ofPattern("MMM d, yyyy - h:mm a", Locale.US);

  waterings.setCellFactory(list -> new ListCell<WateringEvent>() {
   @Override
   protected void updateItem(WateringEvent event, boolean empty) {
    super.updateItem(event, empty);

    if (empty || event == null) {
     setText(null);
    } else {
     String date = event.wateredAt().format(formatter);
     String eventNotes = event.notes();

     if (eventNotes == null || eventNotes.isBlank()) {
      setText(date);
     } else {
      setText(date + "\n" + eventNotes);
     }
    }
   }
  });
  sunlight.getItems().setAll("Low indirect", "Medium indirect", "Bright indirect", "Direct sun");
  setupSpeciesSelector();

  if (MainApp.selectedPlant != null) {
   Plant p = MainApp.selectedPlant;
   heading.setText("Plant Details");
   name.setText(p.name());
   placement.setText(p.placement());
   sunlight.setValue(p.sunlight());
   notes.setText(p.notes());
   restoreSpecies(p.careId());
   refresh();
  } else {
   heading.setText("Add a Plant");
   sunlight.getSelectionModel().selectFirst();
   showRecommendation();
  }

  loadWeather();
 }

 // Builds the species name → care ID map and wires the live suggestion dropdown
 private void setupSpeciesSelector() {
  speciesIds.clear();
  for (String[] row : MainApp.repository.getCareReferences()) {
   if (row.length < 2) continue;
   String id = row[0].trim();
   String commonName = row[1].trim();
   if (!id.isEmpty() && !commonName.isEmpty()) {
    speciesIds.put(commonName, id);
   }
  }

  speciesInput.setPromptText("Search or enter a species...");
  speciesInput.textProperty().addListener((obs, oldText, newText) -> updateSpeciesSuggestions(newText));
  speciesInput.setOnMouseClicked(event -> updateSpeciesSuggestions(speciesInput.getText()));
  speciesInput.setOnKeyPressed(event -> {
   if (event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
    speciesSuggestions.hide();
    event.consume();
   }
  });
 }

 // Filters known species by the current input and shows a ContextMenu of matches
 private void updateSpeciesSuggestions(String input) {
  String text = input == null ? "" : input;
  String query = text.trim().toLowerCase(Locale.ROOT);
  speciesSuggestions.getItems().clear();

  if (query.isEmpty()) {
   speciesSuggestions.hide();
   return;
  }

  int count = 0;
  for (String commonName : speciesIds.keySet()) {
   if (!commonName.toLowerCase(Locale.ROOT).contains(query)) continue;
   MenuItem suggestion = new MenuItem(commonName);
   suggestion.setOnAction(event -> {
    speciesSuggestions.hide();
    speciesInput.setText(commonName);
    speciesInput.positionCaret(commonName.length());
   });
   speciesSuggestions.getItems().add(suggestion);
   if (++count >= MAX_SUGGESTIONS) break;
  }

  boolean exactMatch = speciesIds.keySet().stream()
          .anyMatch(s -> s.equalsIgnoreCase(text.trim()));

  if (!exactMatch) {
   MenuItem custom = new MenuItem("Use \"" + text.trim() + "\" as custom species");
   custom.setOnAction(event -> {
    speciesSuggestions.hide();
    speciesInput.requestFocus();
    speciesInput.positionCaret(speciesInput.getText().length());
   });
   speciesSuggestions.getItems().add(custom);
  }

  if (speciesInput.isFocused() && !speciesSuggestions.getItems().isEmpty()) {
   if (!speciesSuggestions.isShowing()) {
    speciesSuggestions.show(speciesInput, Side.BOTTOM, 0, 0);
   }
  } else {
   speciesSuggestions.hide();
  }
 }

 // Restores the species text field from a known care ID or custom prefix
 private void restoreSpecies(String careId) {
  for (Map.Entry<String, String> entry : speciesIds.entrySet()) {
   if (entry.getValue().equals(careId)) {
    speciesInput.setText(entry.getKey());
    return;
   }
  }
  String customName = careId == null ? "" : careId;
  if (customName.startsWith(CUSTOM_PREFIX)) {
   customName = customName.substring(CUSTOM_PREFIX.length());
  }
  speciesInput.setText(customName);
 }

 // Validates input, resolves care ID (known or custom), and persists the plant
 @FXML
 private void savePlant() {
  String plantName = name.getText().trim();
  String typedSpecies = speciesInput.getText().trim();

  if (plantName.isEmpty()) {
   alert("Please enter a plant name.");
   return;
  }
  if (typedSpecies.isEmpty()) {
   alert("Please enter or select a species.");
   return;
  }

  String careId = null;
  for (Map.Entry<String, String> entry : speciesIds.entrySet()) {
   if (entry.getKey().equalsIgnoreCase(typedSpecies)) {
    careId = entry.getValue();
    break;
   }
  }
  if (careId == null) {
   careId = CUSTOM_PREFIX + typedSpecies;
  }

  Plant old = MainApp.selectedPlant;
  Plant p = new Plant(
          old == null ? UUID.randomUUID().toString() : old.plantId(),
          MainApp.currentUser.userId(),
          careId,
          plantName,
          sunlight.getValue() == null ? "" : sunlight.getValue(),
          placement.getText().trim(),
          notes.getText(),
          old == null ? "" : old.photoPath()
  );

  MainApp.repository.savePlant(p);
  MainApp.selectedPlant = p;
  speciesSuggestions.hide();
  heading.setText("Plant Details");
  refresh();
  MainApp.toastSuccess("Plant saved successfully!");
 }

 // Fetches weather in the background and updates the weather label.
 private void loadWeather() {
  Thread thread = new Thread(() -> {
   WeatherData result = null;

   try {
    result = new WeatherClient().fetch();
   } catch (Exception e) {
    System.err.println("Weather unavailable: " + e.getMessage());
   }

   WeatherData finalResult = result;

   Platform.runLater(() -> {
    weather = finalResult;

    if (finalResult == null) {
     weatherStatus.setText("Weather unavailable (offline mode)");
    } else {
     long celsius = Math.round(finalResult.temperatureC());
     long fahrenheit = Math.round(
             finalResult.temperatureC() * 9.0 / 5.0 + 32
     );

     weatherStatus.setText(
             "San Antonio, TX\n"
                     + "Outdoor temperature: " + celsius + "°C ("
                     + fahrenheit + "°F)\n"
                     + "Outdoor humidity: "
                     + Math.round(finalResult.humidityPercent()) + "%"
     );
    }

    showRecommendation();
   });
  });

  thread.setDaemon(true);
  thread.start();
 }

 // Reloads watering history, reports, and the last-watered label.
 private void refresh() {
  Plant p = MainApp.selectedPlant;

  if (p == null) return;

  waterings.getItems().setAll(
          MainApp.repository.getWaterings(p.plantId())
  );

  reports.getItems().setAll(
          MainApp.repository.getReports(p.plantId())
  );

  LocalDateTime last = p.getLastWatered(MainApp.repository);

  DateTimeFormatter formatter =
          DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

  lastWatered.setText(last == null
          ? "Never watered"
          : "Last watered: " + last.format(formatter));

  showRecommendation();
 }

 // Shows a care recommendation or a custom-species fallback message
 private void showRecommendation() {
  Plant p = MainApp.selectedPlant;

  if (p == null) {
   recommendation.setText("Save this plant to see care recommendations.");
   return;
  }

  if (speciesIds.containsValue(p.careId())) {
   recommendation.setText(careService.suggestCare(p, weather).message());
  } else {
   String customName = p.careId();

   if (customName.startsWith(CUSTOM_PREFIX)) {
    customName = customName.substring(CUSTOM_PREFIX.length());
   }

   recommendation.setText(
           "Custom species: " + customName
                   + "\n\nThis species is not yet in the local care database. "
                   + "Monitor soil moisture, light exposure, and plant condition."
                   + "\n\nSpecies-specific recommendations are not available yet."
   );
  }
 }

 // Confirms and deletes the plant along with its related records
 @FXML
 private void deletePlant() {
  if (MainApp.selectedPlant == null) return;
  Alert confirm = new Alert(
          Alert.AlertType.CONFIRMATION,
          "Delete this plant and its reports/watering history?",
          ButtonType.YES, ButtonType.NO
  );
  if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
   MainApp.repository.deletePlant(MainApp.selectedPlant.plantId());
   MainApp.selectedPlant = null;
   MainApp.show("home-view.fxml");
   MainApp.toastSuccess("Plant deleted successfully!");
  }
 }

 // Records a new watering event for the current plant
 @FXML
 private void markWatered() {
  if (!requireSaved()) return;
  MainApp.repository.saveWatering(new WateringEvent(
          UUID.randomUUID().toString(),
          MainApp.selectedPlant.plantId(),
          LocalDateTime.now(),
          "Recorded in TerraTrack"
  ));
  refresh();
  MainApp.toastSuccess("Watering recorded!");
 }

 // Opens the report form to create a new condition report
 @FXML
 private void newReport() {
  if (!requireSaved()) return;
  MainApp.selectedReport = null;
  MainApp.show("report-form-view.fxml");
 }

 // Opens the report form pre-loaded with the selected report for editing
 @FXML
 private void editReport() {
  PlantConditionReport selected = reports.getSelectionModel().getSelectedItem();
  if (selected == null) {
   alert("Select a report first.");
   return;
  }
  MainApp.selectedReport = selected;
  MainApp.show("report-form-view.fxml");
 }

 // Deletes the selected condition report
 @FXML
 private void deleteReport() {
  PlantConditionReport selected = reports.getSelectionModel().getSelectedItem();
  if (selected == null) return;
  MainApp.repository.deleteReport(selected.reportId());
  refresh();
  MainApp.toastSuccess("Report deleted successfully!");
 }

 // Returns to the home view
 @FXML
 private void back() {
  MainApp.show("home-view.fxml");
 }

 // Guards actions that require a saved plant
 private boolean requireSaved() {
  if (MainApp.selectedPlant == null) {
   alert("Save the plant first.");
   return false;
  }
  return true;
 }

 // Shows a warning toast
 private void alert(String message) {
  MainApp.toastWarning(message);
 }
}