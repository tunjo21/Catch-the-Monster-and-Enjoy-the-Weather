# Catch the Monster 🐱🐶🐦🐟

An interactive Java-based grid game that combines animal movement, monster chasing, real-time weather integration and object-oriented software design.

## Overview

**Catch the Monster** is an interactive grid-based game where players control a team of animals — Cat, Dog and Bird — to chase and catch a randomly moving Monster.

Players earn points whenever an animal catches the Monster. The game also features a dynamic weather system that influences animal behaviour and changes the grid's appearance based on real-time weather conditions.

A Fish helper automatically joins the team if the player is struggling, adding an extra gameplay mechanic.

## Gameplay Features

- **Interactive Movement:** Click on the grid to move the nearest animal toward the Monster.
- **Scoring System:** Earn 10 points whenever an animal successfully catches the Monster.
- **Random Monster Movement:** The Monster moves randomly around the grid.
- **Fish Helper:** A Fish appears after 60 seconds if the score is below 50.
- **Helper Removal:** The Fish leaves once the player reaches 100 points.
- **Dynamic Weather:** Weather conditions influence animal movement and grid appearance.
- **Game Timer:** Each game session lasts 3 minutes, with the option to restart by clicking anywhere.
- **Message System:** Displays notifications when the Fish joins or leaves the team.
- **Collision Handling:** Ensures points are awarded only once per collision.

## Dynamic Weather System

The game integrates real-time weather data through an external HTTP API, creating different gameplay behaviours depending on current weather conditions.

| Weather Condition | Animal Behaviour |
|---|---|
| Rainy | Cat stops moving |
| Windy | Bird stops moving |
| Hot | Dog stops moving |
| Clear | All animals move normally |

- Fish is unaffected by weather conditions.
- Grid colours dynamically change according to the current weather.
- Weather updates are retrieved from an external API.
- A local weather simulation acts as a fallback when the API is unavailable.

## Object-Oriented Programming

### Inheritance and Polymorphism

The game uses inheritance to organise its character classes and reduce code duplication.

- `Actor`: Base class for all drawable game characters.
- `Animal`: Extends `Actor` and provides shared animal behaviour.
- `Cat`, `Dog`, `Bird` and `Fish`: Individual animal classes with their own visual representations.
- `Monster`: Represents the character being chased.

Specific animal classes override `updateDisplay()` to create their unique shapes while reusing the shared `paint(Graphics g)` implementation from `Actor`.

The `Stage` class handles different animal types polymorphically, making the game easier to extend.

### Interfaces

The `Movable` interface defines common movement behaviour:

- `move(Grid grid)`: Handles autonomous movement.
- `moveTowards(Cell target, Grid grid)`: Handles directed movement towards a target.

Both `Animal` and `Monster` implement this interface, allowing the game to handle different moving characters through a common abstraction.

### Generics

Generics provide type safety and flexible data management throughout the game.

Examples include:

- `List<Animal>` for managing animals in `Stage`.
- `Optional<Cell>` for safely retrieving grid cells in `Grid`.
- `List<Polygon>` for storing character shapes in `Actor`.

## Design Patterns

### Strategy Pattern

The game uses the Strategy Design Pattern to separate weather-related grid colour behaviour from the main game logic.

**Key components:**

- `WeatherStrategy`: Defines the weather-based colour selection interface.
- `SmartWeatherStrategy`: Implements the logic for selecting colours based on weather conditions.
- `Stage`: Uses the strategy to dynamically update grid cell colours.

Example:

```java
public interface WeatherStrategy {
    Color getColor(String weather);
}
```

```java
public Color getColor(String weather) {
    if ("Rainy".equals(weather)) return Color.BLUE;
    else if ("Windy".equals(weather)) return Color.GRAY;
    else if ("Hot".equals(weather)) return Color.ORANGE;
    else return Color.WHITE;
}
```

**Benefit:** Separates weather presentation logic from the rest of the game, improving modularity, reusability and maintainability.

## Lambdas and Streams

The project uses Java functional programming features to simplify collection operations.

**Lambda expression:**

```java
animals.removeIf(a -> a instanceof Fish);
```

Removes Fish instances from the animal collection without requiring a manual loop.

**Stream API:**

```java
java.util.Arrays.stream(grid.cells)
    .flatMap(java.util.Arrays::stream)
    .forEach(c -> c.setColor(strategy.getColor(currentWeather)));
```

Updates the colour of every grid cell based on the current weather condition.

## Weather API Integration

The game connects to an external weather service:

`http://13.238.167.130/weather`

The `WeatherFetcher` class uses Java's `HttpClient` to retrieve weather information and update a shared `WeatherData` object.

To maintain a smooth gameplay experience:

- Weather information is fetched from the external API.
- The game responds dynamically to weather updates.
- If the API connection is unavailable or slow, locally simulated weather updates provide a fallback.

This approach demonstrates HTTP communication, asynchronous data handling and defensive programming.

## Technologies Used

- Java 11 / Java 21
- Java Swing / Graphics
- Java HttpClient
- HTTP API Integration
- Object-Oriented Programming
- Strategy Design Pattern
- Generics
- Lambda Expressions
- Java Streams

## How to Run

1. Open the project in VS Code, IntelliJ IDEA or another Java IDE.
2. Ensure Java 11 or Java 21 is installed.
3. Run `Main.java`.
4. Use your mouse to interact with the grid and chase the Monster.
5. Watch the animals respond to changing weather conditions.

## Controls

| Control | Action |
|---|---|
| Mouse Click | Move the nearest animal towards the clicked location and ultimately towards the Monster |
| Click after game ends | Restart the game |

---

*Combining interactive game development, object-oriented programming, design patterns and real-time API integration in Java.*
