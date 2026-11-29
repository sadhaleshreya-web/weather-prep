package weatherprep;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            Geocoder.ResolvedLocation target;
            if (args.length == 0) {
                Config.Location fallback = Config.resolveLocation(args);
                target = new Geocoder.ResolvedLocation("West Lafayette, US", fallback.latitude(), fallback.longitude());
            } else if (args.length == 1) {
                Geocoder geocoder = new Geocoder();
                target = geocoder.lookupCity(args[0]);
            } else if (args.length == 2) {
                Config.Location coords = Config.resolveLocation(args);
                target = new Geocoder.ResolvedLocation("Custom Coordinates", coords.latitude(), coords.longitude());
            } else {
                throw new IllegalArgumentException("Usage: weatherprep.Main [city | latitude longitude]");
            }

            WeatherClient client = new WeatherClient();
            String json = client.fetchForecastJson(target.latitude(), target.longitude());
            WeatherReport report = WeatherParser.parse(json);
            List<String> gear = GearAdvisor.recommendGear(report);

            System.out.printf("Location:     %s (%.4f, %.4f)%n", target.label(), target.latitude(), target.longitude());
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
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
