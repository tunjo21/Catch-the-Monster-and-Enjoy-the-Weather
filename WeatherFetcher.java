import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class WeatherFetcher extends Thread {
    private static WeatherData current = new WeatherData();
    private static final String WEATHER_URL = "http://13.238.167.130/weather";

    public static WeatherData getCurrent() {
        return current;
    }

    @Override
    public void run() {
        System.out.println("WeatherFetcher started, connecting to " + WEATHER_URL);
        while (true) { 
            try {
                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(WEATHER_URL))
                        .header("Accept", "text/event-stream") // tells server we expect continuous data
                        .build();

                client.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                        .thenApply(HttpResponse::body)
                        .thenAccept(this::readStream)
                        .join(); 
            } catch (Exception e) {
                System.err.println("WeatherFetcher connection lost: " + e.getMessage());
            }

            // wait a few seconds before retrying
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ignored) {}
        }
    }

    // This reads the continuous SSE stream
    private void readStream(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseLine(line);
            }
        } catch (Exception e) {
            System.err.println("WeatherFetcher read error: " + e.getMessage());
        }
    }

    // Parse each line and update the WeatherData object
    private void parseLine(String line) {
        try {
            String[] parts = line.split(" ");
            if (parts.length < 5) return;

            String type = parts[1];
            float value = Float.parseFloat(parts[4]);

            switch (type) {
                case "rain":  current.rain  = value; break;
                case "windx": current.windX = value; break;
                case "windy": current.windY = value; break;
                case "temp":  current.temp  = value; break;
            }
        } catch (Exception e) {
            System.err.println("Parse error: " + e.getMessage());
        }
    }
}
