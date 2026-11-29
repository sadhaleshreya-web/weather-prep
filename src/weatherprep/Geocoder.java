package weatherprep;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Geocoder {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final Pattern NAME_PATTERN = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern COUNTRY_PATTERN = Pattern.compile("\"country_code\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern LAT_PATTERN = Pattern.compile("\"latitude\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
    private static final Pattern LON_PATTERN = Pattern.compile("\"longitude\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");

    public record ResolvedLocation(String label, double latitude, double longitude) { }

    private final HttpClient httpClient;

    public Geocoder() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public ResolvedLocation lookupCity(String cityQuery) throws Exception {
        if (cityQuery == null || cityQuery.isBlank()) {
            throw new IllegalArgumentException("City name cannot be blank.");
        }

        String encoded = URLEncoder.encode(cityQuery.trim(), StandardCharsets.UTF_8);
        String url = GEOCODING_URL + "?name=" + encoded + "&count=1&language=en&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Geocoding API request failed with HTTP status " + response.statusCode());
        }

        String body = response.body();
        Matcher latMatcher = LAT_PATTERN.matcher(body);
        Matcher lonMatcher = LON_PATTERN.matcher(body);
        if (!latMatcher.find() || !lonMatcher.find()) {
            throw new IllegalArgumentException("No matching location found for: " + cityQuery);
        }

        double lat = Double.parseDouble(latMatcher.group(1));
        double lon = Double.parseDouble(lonMatcher.group(1));

        Matcher nameMatcher = NAME_PATTERN.matcher(body);
        Matcher countryMatcher = COUNTRY_PATTERN.matcher(body);
        String label = nameMatcher.find()
                ? nameMatcher.group(1) + (countryMatcher.find() ? ", " + countryMatcher.group(1) : "")
                : cityQuery.trim();

        return new ResolvedLocation(label, lat, lon);
    }
}
