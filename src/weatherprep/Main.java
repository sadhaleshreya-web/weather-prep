package weatherprep;

public class Main {
    public static void main(String[] args) {
        try {
            WeatherClient client = new WeatherClient();
            String json = client.fetchForecastJson(Config.DEFAULT_LAT, Config.DEFAULT_LON);
            WeatherReport report = WeatherParser.parse(json);

            System.out.printf("Current Temp: %.1f°F (High: %.1f°F / Low: %.1f°F)%n",
                    report.currentTempF(), report.todayMaxTempF(), report.todayMinTempF());
            System.out.printf("Wind Speed:   %.1f mph%n", report.windSpeedMph());
            System.out.printf("Precip:       %.2f in (Max Prob: %d%%)%n",
                    report.precipitationIn(), report.maxPrecipProbPercent());
            System.out.printf("Weather Code: %d%n", report.weatherCode());
        } catch (Exception e) {
            // Print a concise message and exit non-zero so shell scripts/callers can detect failure cleanly.
            System.err.println("Weather fetch failed: " + e.getMessage());
            System.exit(1);
        }
    }
}
