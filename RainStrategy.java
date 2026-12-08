import java.awt.Color;

public class RainStrategy implements WeatherStrategy {
    @Override
    public Color getColor(String weather) {
        if ("Rainy".equals(weather))
            return Color.BLUE;
        else
            return Color.WHITE;
    }
}
