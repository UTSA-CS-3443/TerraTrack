package com.terratrack;

import com.terratrack.model.*;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class MainApp extends Application {
 public static Stage stage;
 public static final PlantRepository repository = new CsvPlantRepository();
 public static User currentUser;
 public static Plant selectedPlant;
 public static PlantConditionReport selectedReport;

 private static StackPane appRoot;
 private static HBox toastBox;
 private static Label toastText;
 private static Label toastIcon;
 private static PauseTransition toastDelay;
 private static FadeTransition toastFade;

 // Initializes the stage, scene, and loads the login view
 @Override
 public void start(Stage primary) {
  stage = primary;
  stage.setTitle("TerraTrack | Plant Care");
  stage.setMinWidth(850);
  stage.setMinHeight(620);

  appRoot = new StackPane();
  Scene scene = new Scene(appRoot, 1100, 760);
  scene.getStylesheets().add(MainApp.class.getResource("style.css").toExternalForm());
  stage.setScene(scene);

  ensureToast();
  show("login-view.fxml");
  stage.show();
 }

 // Loads and displays the given FXML view, keeping the toast on top
 public static void show(String view) {
  try {
   FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(view));
   Parent page = loader.load();
   ensureToast();
   hideToast();
   appRoot.getChildren().setAll(page, toastBox);
   toastBox.toFront();
  } catch (IOException e) {
   throw new IllegalStateException("Cannot open " + view, e);
  }
 }

 // Creates the toast notification UI once if it doesn't exist
 private static void ensureToast() {
  if (toastBox != null) return;

  toastIcon = new Label("✓");
  toastIcon.getStyleClass().add("app-toast-icon");
  toastText = new Label();
  toastText.setWrapText(true);
  toastText.getStyleClass().add("app-toast-text");

  toastBox = new HBox(10, toastIcon, toastText);
  toastBox.setAlignment(Pos.CENTER_LEFT);
  toastBox.setMaxWidth(390);
  toastBox.setMinHeight(55);
  toastBox.setMaxHeight(90);
  toastBox.setMouseTransparent(true);
  toastBox.setManaged(true);
  toastBox.setVisible(false);
  toastBox.getStyleClass().add("app-toast-success");
  StackPane.setAlignment(toastBox, Pos.BOTTOM_RIGHT);
  StackPane.setMargin(toastBox, new Insets(0, 24, 24, 0));
 }

 // Shows a success toast
 public static void toastSuccess(String message) {
  showToast(message, false);
 }

 // Shows a warning toast
 public static void toastWarning(String message) {
  showToast(message, true);
 }

 // Displays a toast message (success or warning) that auto-hides after 3 seconds
 private static void showToast(String message, boolean warning) {
  if (!Platform.isFxApplicationThread()) {
   Platform.runLater(() -> showToast(message, warning));
   return;
  }
  ensureToast();
  if (toastDelay != null) toastDelay.stop();
  if (toastFade != null) toastFade.stop();

  toastText.setText(message);
  toastIcon.setText(warning ? "!" : "✓");
  toastBox.getStyleClass().removeAll("app-toast-success", "app-toast-warning");
  toastBox.getStyleClass().add(warning ? "app-toast-warning" : "app-toast-success");
  toastBox.setOpacity(1);
  toastBox.setVisible(true);
  toastBox.toFront();

  toastDelay = new PauseTransition(Duration.seconds(3));
  toastDelay.setOnFinished(event -> {
   toastFade = new FadeTransition(Duration.millis(350), toastBox);
   toastFade.setFromValue(1);
   toastFade.setToValue(0);
   toastFade.setOnFinished(done -> toastBox.setVisible(false));
   toastFade.play();
  });
  toastDelay.play();
 }

 // Immediately hides the toast
 private static void hideToast() {
  if (toastBox == null) return;
  if (toastDelay != null) toastDelay.stop();
  if (toastFade != null) toastFade.stop();
  toastBox.setVisible(false);
  toastBox.setOpacity(1);
 }

 public static void main(String[] args) {
  launch(args);
 }
}