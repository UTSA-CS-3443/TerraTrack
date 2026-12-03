package com.terratrack.controller;

import com.terratrack.MainApp;
import com.terratrack.model.*;
import com.terratrack.util.Security;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.UUID;

public class LoginController {
 @FXML private TextField username;
 @FXML private PasswordField password;
 @FXML private Label status;

 // Authenticates the user by username/password and navigates to the home view on success
 @FXML
 private void login() {
  String name = username.getText().trim();
  User user = MainApp.repository.getUsers().stream()
          .filter(u -> u.username().equalsIgnoreCase(name))
          .findFirst()
          .orElse(null);
  if (user == null || !Security.verify(password.getText(), user.passwordHash())) {
   status.setText("Invalid username or password.");
   return;
  }
  MainApp.currentUser = user;
  MainApp.show("home-view.fxml");
 }

 // Validates input, creates a new user with a hashed password, and logs them in
 @FXML
 private void register() {
  String name = username.getText().trim(), pass = password.getText();
  if (!name.matches("[A-Za-z0-9_]{3,30}") || pass.length() < 8) {
   status.setText("Use 3–30 letters/numbers for username and 8+ characters for password.");
   return;
  }
  if (MainApp.repository.getUsers().stream().anyMatch(u -> u.username().equalsIgnoreCase(name))) {
   status.setText("Username already exists.");
   return;
  }
  User user = new User(UUID.randomUUID().toString(), name, Security.hash(pass));
  MainApp.repository.saveUser(user);
  MainApp.currentUser = user;
  MainApp.show("home-view.fxml");
 }
}