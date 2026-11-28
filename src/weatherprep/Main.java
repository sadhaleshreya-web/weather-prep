package weatherprep;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            Config.Location location = Config.resolveLocation(args);
            WeatherClient client = new WeatherClient();
            String json = client.fetchForecastJson(location.latitude(), location.longitude());
            WeatherReport report = WeatherParser.parse(json);
            List<String> gear = GearAdvisor.recommendGear(report);

            System.out.printf("Location:     %.4f, %.4f%n", location.latitude(), location.longitude());
            System.out.printf("Current Temp: %.1f°F (High: %.1f°F / Low: %.1f°F)%n",
                    report.currentTempF(), report.todayMaxTempF(), report.todayMinTempF());
            System.out.printf("Wind Speed:   %.1f mph%n", report.windSpeedMph());
            System.out.printf("Precip:       %.2f in (Max Prob: %d%%)%n",
                    report.precipitationIn(), report.maxPrecipProbPercent());
            System.out.printf("Weather Code: %d%n", report.weatherCode());
            System.out.println("Recommended Gear:");
            for (String item : gear) {
                System.out.println("  - " + item);
            }
        } catch (Exception e) {
            // Print a concise message and exit non-zero so shell scripts/callers can detect failure cleanly.
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
