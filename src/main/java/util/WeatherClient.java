package util;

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
 * Utility client for fetching live weather data from the Open-Meteo REST API.
 */
public class WeatherClient {

    // API endpoint configured with default San Antonio coordinates (Central Texas class project target)
    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=29.4241&longitude=-98.4936&current=temperature_2m,relative_humidity_2m,precipitation&timezone=America%2FChicago";

    // Timeout settings to prevent network hanging
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(4);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(6);

    /**
     * Fetches current weather data (temperature, precipitation, humidity, and timestamp)
     * for San Antonio via Open-Meteo.
     *
     * @return A {@link WeatherData} object populated with current metrics, or {@code null} if the request fails.
     */
    public static WeatherData fetch() {
        try {
            // Build the HTTP client with a connection timeout
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(CONNECT_TIMEOUT)
                    .build();

            // Construct the HTTP GET request
            HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                    .timeout(REQUEST_TIMEOUT)
                    .GET()
                    .build();

            // Send the request synchronously and handle response as a String
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check for non-200 OK HTTP status code
            if (response.statusCode() != 200) {
                return null;
            }

            // Parse the JSON response body
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response.body());
            JsonNode currentNode = rootNode.path("current");

            // Extract individual metric values from the "current" JSON object
            double temperature = currentNode.path("temperature_2m").asDouble();
            double precipitation = currentNode.path("precipitation").asDouble();
            double humidity = currentNode.path("relative_humidity_2m").asDouble();
            LocalDateTime time = LocalDateTime.parse(currentNode.path("time").asText());

            // Construct and return the domain model object
            return new WeatherData(temperature, precipitation, humidity, time);

        } catch (Exception e) {
            // Catch connection timeouts, IO exceptions, or JSON parsing errors safely
            return null;
        }
    }
}