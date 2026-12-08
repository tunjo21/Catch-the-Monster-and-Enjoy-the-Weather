import java.awt.Color;

public class WindStrategy implements WeatherStrategy {
    @Override
    public Color getColor(String weather) {
        if ("Windy".equals(weather)) {
            return Color.GRAY;   // Gray tiles when windy
        } else {
            return Color.WHITE;  // White otherwise
        }
    }
}
