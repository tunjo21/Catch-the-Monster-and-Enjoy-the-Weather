import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Stage {
    Grid grid;
    List<Animal> animals;
    Monster monster;
    int score = 0;
    long startTime;
    boolean fishAdded = false;
    String message = "";
    long messageTime = 0;
    WeatherStrategy strategy;
    boolean gameOver = false;
    int highestScore = 0;
    String currentWeather = "Clear";
    String restingAnimal = "None";
    long lastWeatherUpdate = 0;

    public Stage() {
        new WeatherFetcher().start();

        grid = new Grid();
        animals = new ArrayList<>();
        animals.add(new Cat(grid.cellAtColRow(0, 6).get()));
        animals.add(new Dog(grid.cellAtColRow(0, 15).get()));
        animals.add(new Bird(grid.cellAtColRow(12, 9).get()));
        monster = new Monster(grid.cellAtColRow(10, 10).get());

        startTime = System.currentTimeMillis();
        strategy = new SmartWeatherStrategy();
    }

    public void paint(Graphics g, Point mouseLoc) {
        grid.paint(g, mouseLoc);
        for (Animal a : animals) a.paint(g);

        g.setColor(java.awt.Color.RED);
        g.fillRect(monster.loc.x, monster.loc.y, Cell.size, Cell.size);

        // Side panel
        g.setColor(java.awt.Color.GRAY);
        g.fillRect(grid.cells[0].length * Cell.size + 20, 30, 295, 230);
        g.setColor(java.awt.Color.PINK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Score: " + score, grid.cells[0].length * Cell.size + 30, 60);
        g.drawString("Highest: " + highestScore, grid.cells[0].length * Cell.size + 30, 90);
        g.drawString("Weather: " + currentWeather, grid.cells[0].length * Cell.size + 30, 120);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Resting: " + restingAnimal, grid.cells[0].length * Cell.size + 30, 150);
        g.setColor(java.awt.Color.BLACK);
        g.drawRect(grid.cells[0].length * Cell.size + 20, 30, 295, 230);

        
        // Game over display
        if (gameOver) {
            g.setColor(java.awt.Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("GAME OVER!", grid.cells[0].length * Cell.size + 30, 190);
            g.drawString("CLICK ANYWHERE TO RESTART <3", grid.cells[0].length * Cell.size + 30, 210);
        }
    }

    public void update() {
    if (gameOver) return;

    // Random monster movement
    if (new java.util.Random().nextInt(80) == 0) {
        monster.move(grid);
        monster.setScored(false);
    }

    long now = System.currentTimeMillis();

    // WEATHER UPDATE (every 10 seconds)
    if (now - lastWeatherUpdate > 10000) {
        lastWeatherUpdate = now;
        WeatherData w = WeatherFetcher.getCurrent();

        // Simulate faster-changing weather
        w.rain  += (Math.random() - 0.3) * 0.3;
        w.windX += (Math.random() - 0.5) * 0.1;
        w.windY += (Math.random() - 0.5) * 0.1;
        w.temp  += (Math.random() - 0.5) * 0.1;

        // Clamp between 0–1
        w.rain  = Math.min(1, Math.max(0, w.rain));
        w.windX = Math.min(1, Math.max(0, w.windX));
        w.windY = Math.min(1, Math.max(0, w.windY));
        w.temp  = Math.min(1, Math.max(0, w.temp));

        //Determine dominant weather
        float maxRain = w.rain;
        float maxWind = Math.max(w.windX, w.windY);
        float maxTemp = w.temp;

        if (maxRain > 0.4 && maxRain >= maxWind && maxRain >= maxTemp) {
            currentWeather = "Rainy";
        } else if (maxWind > 0.4 && maxWind >= maxTemp) {
            currentWeather = "Windy";
        } else if (maxTemp > 0.4) {
            currentWeather = "Hot";
        } else {
            currentWeather = "Clear";
        }

        // Animal behavior + resting logic
        restingAnimal = "None";
        for (Animal a : animals) {
            boolean shouldStop = false;
            if (a instanceof Cat && "Rainy".equals(currentWeather)) {
                shouldStop = true;
                restingAnimal = "Cat";
            } else if (a instanceof Bird && "Windy".equals(currentWeather)) {
                shouldStop = true;
                restingAnimal = "Bird";
            } else if (a instanceof Dog && "Hot".equals(currentWeather)) {
                shouldStop = true;
                restingAnimal = "Dog";
            }
            a.setCanMove(!shouldStop);
            a.color = a.canMove() ? a.baseColor : java.awt.Color.LIGHT_GRAY;
        }

        // Update grid color using strategy
        java.util.Arrays.stream(grid.cells)
            .flatMap(java.util.Arrays::stream)
            .forEach(c -> c.setColor(strategy.getColor(currentWeather)));
    }

    // GAME TIMER
    long elapsed = (System.currentTimeMillis() - startTime) / 1000;
    if (!gameOver && elapsed >= 180) {
        gameOver = true;
        if (score > highestScore) highestScore = score;
        return;
    }

     if (elapsed >= 60 && score < 50 && !fishAdded) {
        animals.add(new Fish(grid.cellAtColRow(5, 5).get()));
        fishAdded = true;
        message = ("A Fish has joined the team to help you!");
        messageTime = System.currentTimeMillis();
    }

    if(score >=100) {
      for(int i = animals.size() - 1; i >= 0; i--) {
        Animal a = animals.get(i);
        if (a instanceof Fish) {
          animals.remove(i);

        }
      }
      if (fishAdded) {
        message = "Fish is saying bye bye!";
        messageTime = System.currentTimeMillis();
        fishAdded = false;
      }
    }
}

    public void handleClick(Point p) {
        if (gameOver) {
            restartGame();
            return;
        }

        Optional<Cell> clicked = grid.cellAtPoint(p);
        if (clicked.isPresent()) {
            Animal nearest = animals.get(0);
            double minDist = Double.MAX_VALUE;
            for (Animal a : animals) {
                double d = p.distance(a.loc.x, a.loc.y);
                if (d < minDist) { minDist = d; nearest = a; }
            }

            if (nearest.canMove()) {
                nearest.moveTowards(monster.loc, grid);
            } else {
                message = nearest.getClass().getSimpleName() + " cannot move right now!";
                messageTime = System.currentTimeMillis();
            }

            if (nearest.loc == monster.loc && !monster.isScored()) {
                score += nearest.scoreValue;
                if (score > highestScore) highestScore = score;
                int randCol = (int)(Math.random() * grid.cells.length);
                int randRow = (int)(Math.random() * grid.cells[0].length);
                monster.loc = grid.cellAtColRow(randCol, randRow).get();
            }
        }
    }

    public void restartGame() {
        gameOver = false;
        score = 0;
        fishAdded = false;
        message = "";
        messageTime = 0;
        restingAnimal = "None";
        startTime = System.currentTimeMillis();
        animals.clear();

        animals.add(new Cat(grid.cellAtColRow(0, 6).get()));
        animals.add(new Dog(grid.cellAtColRow(0, 15).get()));
        animals.add(new Bird(grid.cellAtColRow(12, 9).get()));
        monster = new Monster(grid.cellAtColRow(10, 10).get());
    }
}
