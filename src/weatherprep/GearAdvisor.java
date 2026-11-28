package weatherprep;

import java.util.ArrayList;
import java.util.List;

public class GearAdvisor {

    public static List<String> recommendGear(WeatherReport report) {
        List<String> gear = new ArrayList<>();

        // Use the lower of current or daily min temp so an evening drop doesn't leave someone underdressed.
        double tempF = Math.min(report.currentTempF(), report.todayMinTempF());

        if (tempF < 10.0) {
            gear.add("Avoid going out, but if you must, then cover up fully with heavy layers and insulate yourself with a thick coat, gloves, a hat, and a scarf.");
        } else if (tempF <= 32.0) {
            gear.add("Wear a heavy coat, gloves, and a scarf today.");
        } else if (tempF <= 50.0) {
            gear.add("Wear a thinner jacket, hoodie, or sweater/sweatshirt today.");
        } else if (tempF <= 70.0) {
            gear.add("Full sleeves or something lighter depending on personal taste should be perfect for today.");
        } else if (tempF <= 90.0) {
            gear.add("Today is a perfect day for tshirts, tank tops, shorts, and anything to keep cool. Remember sunscreen.");
        } else {
            gear.add("It is very hot today, so make sure to have some way to protect from any sunshine, heat, and enough water for hydration.");
        }

        // WMO codes 71-77 and 85-86 indicate snow fall, snow grains, or snow showers.
        int code = report.weatherCode();
        boolean snowLikely = (code >= 71 && code <= 77) || (code >= 85 && code <= 86);

        if (snowLikely) {
            gear.add("Wear boots and a coat if you head out in the snow.");
        }

        // Recommend an umbrella when precipitation probability reaches 30% or higher (and it isn't snowing).
        if (!snowLikely && report.maxPrecipProbPercent() >= 30) {
            gear.add("Bring an umbrella in case of rain.");
        }

        return gear;
    }
}
