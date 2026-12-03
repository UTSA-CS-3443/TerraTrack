package com.terratrack.util;

import com.terratrack.model.WeatherData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Utility client for fetching live weather data from Open-Meteo.
 */
public class WeatherClient {

 // Fetches current outdoor weather conditions for San Antonio.
 public WeatherData fetch() {
  try {
   // Default coordinates for the Central Texas project.
   String url = "https://api.open-meteo.com/v1/forecast?latitude=29.4241&longitude=-98.4936&current=temperature_2m,relative_humidity_2m,precipitation&timezone=America%2FChicago";

   // Builds the HTTP client with a connection timeout.
   HttpClient client = HttpClient.newBuilder()
           .connectTimeout(Duration.ofSeconds(4))
           .build();

   // Constructs the HTTP request with a request timeout.
   HttpRequest request = HttpRequest.newBuilder(URI.create(url))
           .timeout(Duration.ofSeconds(6))
           .GET()
           .build();

   // Sends the request and retrieves the response.
   HttpResponse<String> response = client.send(
           request, HttpResponse.BodyHandlers.ofString());

   // Returns null if the request was unsuccessful.
   if (response.statusCode() != 200) {
    return null;
   }

   // Parses the current weather information.
   JsonNode current = new ObjectMapper()
           .readTree(response.body())
           .path("current");

   // Creates a WeatherData object from the API response.
   return new WeatherData(
           current.path("temperature_2m").asDouble(),
           current.path("precipitation").asDouble(),
           current.path("relative_humidity_2m").asDouble(),
           LocalDateTime.parse(current.path("time").asText()));

  } catch (Exception e) {
   // Returns null if weather information is unavailable.
   return null;
  }
 }
}