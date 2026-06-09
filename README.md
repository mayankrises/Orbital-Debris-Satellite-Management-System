# OrbitGuard: Orbital Debris & Satellite Management System

OrbitGuard is a Java-based console application designed as a comprehensive capstone project. It simulates a ground control station that monitors Earth's orbital traffic, calculates collision trajectories between active satellites and space debris, and autonomously executes evasive maneuvers to prevent the Kessler Syndrome.

Beyond its domain application, OrbitGuard was meticulously engineered to serve as a showcase of Object-Oriented Programming (OOP) paradigms and advanced Java concepts.

## Features

- **Interactive CLI:** A `Scanner`-based command-line interface to deploy satellites, track debris, and monitor system status.
- **Real-time Collision Scanning:** Calculates 3D distances between all tracked entities. If an imminent collision is detected, custom exceptions are thrown.
- **Autonomous Evasive Maneuvers:** Satellites attempt to evade collisions by consuming fuel.
- **Dynamic Debris Conversion:** If a satellite lacks the fuel to evade a collision, it suffers a critical failure, shuts down its active threads, and is permanently converted into untrackable space debris (with a unique `DEB<-SAT-XXXX` ID).
- **Asynchronous Telemetry:** Active satellites utilize multithreading to actively run in the background, pinging telemetry without blocking the main console menu.

## Core OOP & Java Concepts Demonstrated

This project successfully maps the following concepts to a real-world simulation:
1. **Basic Constructs:** I/O scanning, formatting, control flows (`if/else`, `switch`), and array iteration.
2. **Core OOP:** Encapsulation of coordinates/fuel, parameterized constructors, and object references.
3. **Inheritance & Polymorphism:** `ActiveSatellite` and `SpaceDebris` inherit from `OrbitalEntity`. Dynamic method dispatch is used to poll telemetry generically.
4. **Advanced OOP:** `abstract` classes, `Interfaces` (`Maneuverable`), HAS-A aggregation (`PropulsionSystem`), and usage of `super` and `this`.
5. **Exceptions & Multithreading:** Custom `CollisionImminentException` and `FuelDepletedException`. Implemented the `Runnable` interface for concurrent operations.

## Project Structure

The project utilizes a flat directory structure for ease of compilation:

- `Main.java` - Application entry point.
- `GroundControl.java` - Central controller, list management, and CLI handler.
- `OrbitalEntity.java` - Abstract base class for all orbital objects.
- `ActiveSatellite.java` - Concrete class for satellites (implements multithreading and maneuvers).
- `SpaceDebris.java` - Concrete class for uncontrollable space junk.
- `PropulsionSystem.java` - Aggregated component handling fuel logic.
- `Maneuverable.java` - Interface dictating evasion contracts.
- `CollisionImminentException.java` - Custom exception for collision warnings.
- `FuelDepletedException.java` - Custom exception for hardware failures.

## How to Compile and Run

Ensure you have the Java Development Kit (JDK) installed on your machine.

1. **Navigate to the project directory:**
   ```bash
   cd OrbitGuard
   ```

2. **Compile the Java files:**
   ```bash
   javac *.java
   ```

3. **Run the Application:**
   ```bash
   java Main
   ```

## Usage Example

1. Start the application and select `1` to **Deploy Satellite**.
2. Name the satellite `Hubble` and give it `0` fuel.
3. Select `2` to **Track Debris** and place it at the exact same coordinates.
4. Select `3` to **Scan for Collisions**.
5. Watch as the system detects the threat, attempts an evasion, throws a `FuelDepletedException`, and converts `Hubble` into a dead piece of space debris!
