package com.terratrack.controller;

import com.terratrack.MainApp;
import com.terratrack.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.*;
import java.util.*;

public class ReportController {
 @FXML private ComboBox<String> tag, moisture;
 @FXML private TextArea note;

 // Populates dropdowns and pre-fills fields when editing an existing report
 @FXML
 private void initialize() {
  tag.getItems().setAll("Healthy", "Drooping", "Yellowing", "Brown tips", "Pests", "Other");
  moisture.getItems().setAll("Dry", "Slightly dry", "Moist", "Wet", "Unknown");
  tag.getSelectionModel().selectFirst();
  moisture.getSelectionModel().selectFirst();
  if (MainApp.selectedReport != null) {
   tag.setValue(MainApp.selectedReport.tags());
   moisture.setValue(MainApp.selectedReport.soilMoisture());
   note.setText(MainApp.selectedReport.note());
  }
 }

 // Creates or updates the condition report and returns to the plant detail view
 @FXML
 private void submitReport() {
  PlantConditionReport old = MainApp.selectedReport;
  PlantConditionReport report = new PlantConditionReport(
          old == null ? UUID.randomUUID().toString() : old.reportId(),
          MainApp.selectedPlant.plantId(),
          MainApp.currentUser.userId(),
          tag.getValue(),
          note.getText(),
          "",
          old == null ? LocalDateTime.now() : old.createdAt(),
          moisture.getValue()
  );
  MainApp.repository.saveReport(report);
  MainApp.selectedReport = null;
  MainApp.show("plant-detail-view.fxml");
 }

 // Discards changes and returns to the plant detail view
 @FXML
 private void cancel() {
  MainApp.selectedReport = null;
  MainApp.show("plant-detail-view.fxml");
 }
}