import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;

public class Cell extends Rectangle {
    static int size = 35;
    char col;
    int row;
    private Color color = Color.WHITE;

    public Cell(char inCol, int inRow, int x, int y) {
        super(x, y, size, size);
        col = inCol;
        row = inRow;
    }

    public void setColor(Color newColor) {
        this.color = newColor;
    }

    public void paint(Graphics g, Point mousePos) {

        // if (contains(mousePos)) {
        //     g.setColor(Color.GRAY);
        // } else {
        //     g.setColor(Color.WHITE);
        // }
        // g.fillRect(x, y, size, size);
        // g.setColor(Color.BLACK);
        // g.drawRect(x, y, size, size);
         g.setColor(color);
        g.fillRect(x, y, size, size);

        // Border highlight when hovering
        if (contains(mousePos)) {
            g.setColor(Color.GRAY);
            g.drawRect(x, y, size, size);
        } else {
            g.setColor(Color.BLACK);
            g.drawRect(x, y, size, size);
        }
    }

    public boolean contains(Point p) {
         return p != null && super.contains(p);
    }
}
