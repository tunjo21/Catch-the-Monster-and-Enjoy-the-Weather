import java.awt.Color;

public class SmartWeatherStrategy implements WeatherStrategy {

    @Override
    public Color getColor(String weather) {
        if ("Rainy".equals(weather)) {
            return Color.BLUE;        // Rainy = Blue
        } else if ("Windy".equals(weather)) {
            return Color.GRAY;        // Windy = Gray
        } else if ("Hot".equals(weather)) {
            return Color.ORANGE;      // Hot = Orange
        } else {
            return Color.WHITE;       // Clear = Green
        }
    }
}