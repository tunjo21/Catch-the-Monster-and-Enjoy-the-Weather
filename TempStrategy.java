import java.awt.Color;

public class TempStrategy implements WeatherStrategy {
    @Override
    public Color getColor(String weather) {
        if ("Hot".equals(weather)) {
            return Color.ORANGE;   // Hot weather → orange grid
        } else {
            return Color.WHITE;    // Normal/other → white grid
        }
    }
}
