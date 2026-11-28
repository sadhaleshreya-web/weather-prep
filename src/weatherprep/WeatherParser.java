package weatherprep;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WeatherParser {

    public static WeatherReport parse(String json) {
// Isolates top-level blocks first inside both metadata/units blocks and actual forecast blocks
String currentBlock = extractObject(json, "current");
        String dailyBlock = extractObject(json, "daily");

        double currentTempF = extractNumber(currentBlock, "temperature_2m");
        double precipitationIn = extractNumber(currentBlock, "precipitation");
        double windSpeedMph = extractNumber(currentBlock, "wind_speed_10m");
        int weatherCode = (int) extractNumber(currentBlock, "weather_code");
// Open-Meteo returns daily metrics as parallel arrays ordered chronologically, starting at 0
double todayMaxTempF = extractFirstArrayNumber(dailyBlock, "temperature_2m_max");
        double todayMinTempF = extractFirstArrayNumber(dailyBlock, "temperature_2m_min");
        int maxPrecipProbPercent = (int) extractFirstArrayNumber(dailyBlock, "precipitation_probability_max");

        return new WeatherReport(
                currentTempF,
                precipitationIn,
                windSpeedMph,
                weatherCode,
                todayMaxTempF,
                todayMinTempF,
                maxPrecipProbPercent
        );
    }
private static String extractObject(String json, String key) {
        String marker = "\"" + key + "\":{";
        int start = json.indexOf(marker);
        if (start == -1) {
            throw new IllegalArgumentException("Missing JSON object: " + key);
        }
        int braceStart = start + marker.length() - 1;
        int depth = 0;
        for (int i = braceStart; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return json.substring(braceStart, i + 1);
                }
            }
        }
        throw new IllegalArgumentException("Unclosed JSON object: " + key);
    }

    private static double extractNumber(String block, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
        Matcher m = p.matcher(block);
        if (!m.find()) {
            throw new IllegalArgumentException("Missing numeric field: " + key);
        }
        return Double.parseDouble(m.group(1));
    }

    private static double extractFirstArrayNumber(String block, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)");
        Matcher m = p.matcher(block);
        if (!m.find()) {
            throw new IllegalArgumentException("Missing array field: " + key);
        }
        return Double.parseDouble(m.group(1));
    }
}
