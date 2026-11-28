package weatherprep;
public class Main {
public static void main(String[] args) {
try {
WeatherClient client = new WeatherClient();
String json = client.fetchForecastJson(Config.DEFAULT_LAT, Config.DEFAULT_LON);
System.out.println("Fetched forecast successfully:");
System.out.println(json);
} catch (Exception e) {
System.out.println("Error fetching forecast: " + e.getMessage());
e.printStackTrace();
}
}
}
