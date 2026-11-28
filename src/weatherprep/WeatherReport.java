package weatherprep;

public record WeatherReport(
        double currentTempF,
        double precipitationIn,
        double windSpeedMph,
        int weatherCode,
        double todayMaxTempF,
        double todayMinTempF,
        int maxPrecipProbPercent
) {}
