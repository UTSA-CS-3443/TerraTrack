# TerraTrack — JavaFX Plant Care App

## Application Description
TerraTrack is a JavaFX desktop application designed to help users manage and care for their houseplants. Users can maintain a personal plant collection, track watering history, create and edit plant condition reports, and receive plant care recommendations based on plant species, watering history, and local weather conditions. The application follows the Model-View-Controller (MVC) architecture and uses CSV files for persistent data storage.

## Contributors
- Carl Escala
- Kaleb Grabast
- Isaiah McMillan
- Allen Navarro

## Requirements
- JDK 21 (Temurin 21 recommended; JDK 25 can compile with release 21)
- Maven 3.9+
- JavaFX 21
- Apache Commons CSV
- Internet access for initial Maven dependency downloads and live weather information

All required Maven dependencies are configured in `pom.xml`.

## Run in IntelliJ IDEA
1. Clone the team GitHub repository or download and extract the ZIP to a normal writable folder.
2. Open the **TerraTrack** folder in IntelliJ (open `pom.xml` as a Maven project).
3. Set Project SDK to JDK 21 or later and reload Maven dependencies.
4. In the Maven tool window, run **Plugins → javafx → javafx:run**.
   Or from a terminal in the project directory run `mvn clean javafx:run`.
5. Create an account on the login screen (username 3–30 alphanumeric/underscore characters; password 8+ characters).
6. Add a plant, save it, log watering, and create and edit condition reports.

## Data files
The `data/` directory contains 5 CSV files:

- `users.csv` — user account information.
- `plants.csv` — personal plant collections.
- `plant_care_reference.csv` — plant species and general care requirements.
- `watering_events.csv` — plant watering history.
- `plant_condition_reports.csv` — plant condition reports.

Weather comes from an API and is not stored as a CSV. The app reads/writes `data/` relative to its working directory. Run from the project root.

## Important implementation notes
- Weather is **outdoor San Antonio weather**, not an indoor sensor. Advice always asks the user to check soil and actual indoor conditions.
- The application uses sample general plant care guidance, not a medical or horticultural diagnosis.
- API service uses Open-Meteo's publicly available endpoint, subject to its terms and availability.
- Users can add custom plant species that are not included in the built-in plant species catalog.

## Known issues and limitations
- Live weather information requires an active internet connection.
- Custom plant species may receive less detailed care recommendations than species included in the built-in catalog.
- Plant care recommendations are general guidelines and cannot account for every indoor environmental condition.
- Application data is stored locally using CSV files and is not synchronized across devices.
- The application must be run from the project root to correctly locate its data files.

## Project layout
- `src/main/java/com/terratrack/model/` — model and CSV repository
- `src/main/java/com/terratrack/controller/` — four JavaFX controllers
- `src/main/java/com/terratrack/util/` — password hashing and weather client
- `src/main/resources/com/terratrack/` — FXML and CSS
- `data/` — CSV files

## UML alignment
Models: User, Plant, PlantConditionReport, WateringEvent, WeatherData, PlantCareService, CareRecommendation, PlantRepository, CsvPlantRepository.

Controllers: LoginController, HomeController, PlantController, ReportController.

Views: login-view.fxml, home-view.fxml, plant-detail-view.fxml, report-form-view.fxml.

[View TerraTrack UML Class Diagram](TerraTrack_UML.pdf)

## GitHub Repository
All application source code, resources, data files, and documentation are maintained in the official team GitHub repository:

https://github.com/UTSA-CS-3443/TerraTrack