package weatherprep;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class WeatherClient {
    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private final HttpClient httpClient;

    public WeatherClient() {
this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String fetchForecastJson(double latitude, double longitude)
            throws IOException, InterruptedException {
// Request imperial units and local timezone directly from Open-Meteo
String url = String.format(
                "%s?latitude=%.4f&longitude=%.4f&current=temperature_2m,precipitation,weather_code,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto",
                BASE_URL, latitude, longitude
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString()
        );
// Check status explicitly before parsing
if (response.statusCode() != 200) {
            throw new IOException("Weather API returned HTTP " + response.statusCode());
        }

        return response.body();
    }
}
