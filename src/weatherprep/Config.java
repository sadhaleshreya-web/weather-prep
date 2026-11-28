package weatherprep;

public class Config {
//Default coordinates are Purdue University
public static final double DEFAULT_LAT = 40.4240;
    public static final double DEFAULT_LON = -86.9290;

    public record Location(double latitude, double longitude) {}

    public static Location resolveLocation(String[] args) {
        if (args.length == 0) {
            return new Location(DEFAULT_LAT, DEFAULT_LON);
        }
// Require both latitude and longitude together
if (args.length != 2) {
            throw new IllegalArgumentException("Usage: weatherprep.Main [latitude longitude]");
        }

        double lat;
        double lon;
        try {
            lat = Double.parseDouble(args[0]);
            lon = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Latitude and longitude must be valid numbers.", e);
        }
if (lat < -90.0 || lat > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (lon < -180.0 || lon > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }

        return new Location(lat, lon);
    }
}
