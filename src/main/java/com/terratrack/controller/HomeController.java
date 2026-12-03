package com.terratrack.controller;

import com.terratrack.MainApp;
import com.terratrack.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.*;

public class HomeController {
 @FXML private Label welcome;
 @FXML private ListView<Plant> plantList;
 @FXML private TextField search;

 // Sets welcome text, loads plants, and wires search filtering + double-click handler
 @FXML
 private void initialize() {
  welcome.setText("Welcome, " + MainApp.currentUser.username());
  loadPlants();
  search.textProperty().addListener((a, b, c) -> loadPlants());
  plantList.setOnMouseClicked(e -> {
   if (e.getClickCount() == 2) openPlant();
  });
 }

 // Filters the current user's plants by the search term and refreshes the ListView
 @FXML
 private void loadPlants() {
  String term = search.getText() == null ? "" : search.getText().toLowerCase();
  plantList.getItems().setAll(
          MainApp.repository.findPlants(MainApp.currentUser.userId()).stream()
                  .filter(p -> p.name().toLowerCase().contains(term))
                  .toList()
  );
 }

 // Opens the selected plant in the detail view
 @FXML
 private void openPlant() {
  Plant p = plantList.getSelectionModel().getSelectedItem();
  if (p == null) return;
  MainApp.selectedPlant = p;
  MainApp.show("plant-detail-view.fxml");
 }

 // Clears selection and opens the detail view to add a new plant
 @FXML
 private void addPlant() {
  MainApp.selectedPlant = null;
  MainApp.show("plant-detail-view.fxml");
 }

 // Clears session state and returns to the login screen
 @FXML
 private void logout() {
  MainApp.currentUser = null;
  MainApp.selectedPlant = null;
  MainApp.show("login-view.fxml");
 }
}