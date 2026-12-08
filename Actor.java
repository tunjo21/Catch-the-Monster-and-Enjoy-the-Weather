import java.awt.Color;
import java.awt.Graphics;
import java.awt.Polygon;
import java.util.List;

public abstract class Actor {
    public Color color;
    public Color baseColor;
    public Cell loc;
    public List<Polygon> display;

    public Actor(Color baseColor) {
        this.baseColor = baseColor;
        this.color = baseColor;
    }

    public void resetColor() {
        this.color = baseColor;
    }
    public void paint(Graphics g) {
        for (Polygon p : display) {
            g.setColor(color);
            g.fillPolygon(p);
            g.setColor(Color.GRAY);
            g.drawPolygon(p);
        }
    }
}
