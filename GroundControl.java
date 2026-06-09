import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GroundControl {
    private List<OrbitalEntity> trackedEntities;
    private List<Thread> activeThreads;
    private boolean systemRunning;
    private final double COLLISION_THRESHOLD = 10.0;
    
    public GroundControl() {
        trackedEntities = new ArrayList<>();
        activeThreads = new ArrayList<>();
        systemRunning = true;
    }
    
    public void startSystem() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Welcome to OrbitGuard Ground Control ===");
        
        while (systemRunning) {
            System.out.println("\nAvailable Commands: ");
            System.out.println("1. Deploy Satellite");
            System.out.println("2. Track New Debris");
            System.out.println("3. Scan for Collisions");
            System.out.println("4. System Status");
            System.out.println("5. Remove Satellite");
            System.out.println("6. Remove Debris");
            System.out.println("7. Shutdown System");
            System.out.print("Enter command: ");
            
            try {
                String input = scanner.nextLine();
                if (input.trim().isEmpty()) continue;
                int choice = Integer.parseInt(input);
                
                switch (choice) {
                    case 1:
                        deploySatellite(scanner);
                        break;
                    case 2:
                        trackDebris(scanner);
                        break;
                    case 3:
                        scanForCollisions();
                        break;
                    case 4:
                        printStatus();
                        break;
                    case 5:
                        removeSatellite(scanner);
                        break;
                    case 6:
                        removeDebris(scanner);
                        break;
                    case 7:
                        shutdownSystem();
                        break;
                    default:
                        System.out.println("Invalid command. Try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }
        scanner.close();
    }
    
    private boolean isIdUnique(String id) {
        for (OrbitalEntity entity : trackedEntities) {
            if (entity.getId().equalsIgnoreCase(id)) {
                return false;
            }
        }
        return true;
    }
    
    private void deploySatellite(Scanner scanner) {
        try {
            System.out.print("Enter Satellite ID (will be prefixed with SAT-): ");
            String baseId = scanner.nextLine().trim();
            String id = baseId.toUpperCase().startsWith("SAT-") ? baseId : "SAT-" + baseId;
            
            if (!isIdUnique(id)) {
                System.out.println("Error: An entity with ID '" + id + "' already exists! Deployment cancelled.");
                return;
            }
            
            System.out.print("Enter X coordinate: ");
            double x = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Y coordinate: ");
            double y = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Z coordinate: ");
            double z = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Initial Fuel Level: ");
            double fuel = Double.parseDouble(scanner.nextLine());
            
            ActiveSatellite sat = new ActiveSatellite(id, x, y, z, fuel);
            trackedEntities.add(sat);
            
            // Start telemetry thread
            Thread t = new Thread(sat);
            activeThreads.add(t);
            t.start();
            
            System.out.println("Satellite " + id + " deployed successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input. Deployment cancelled.");
        }
    }
    
    private void trackDebris(Scanner scanner) {
        try {
            System.out.print("Enter Debris ID (will be prefixed with DEBRIS-): ");
            String baseId = scanner.nextLine().trim();
            String id = baseId.toUpperCase().startsWith("DEBRIS-") ? baseId : "DEBRIS-" + baseId;
            
            if (!isIdUnique(id)) {
                System.out.println("Error: An entity with ID '" + id + "' already exists! Tracking cancelled.");
                return;
            }
            
            System.out.print("Enter X coordinate: ");
            double x = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Y coordinate: ");
            double y = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Z coordinate: ");
            double z = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Mass (kg): ");
            double mass = Double.parseDouble(scanner.nextLine());
            
            SpaceDebris debris = new SpaceDebris(id, x, y, z, mass);
            trackedEntities.add(debris);
            
            System.out.println("Debris " + id + " is now being tracked.");
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid numeric input. Tracking cancelled.");
        }
    }
    
    private void scanForCollisions() {
        System.out.println("\n--- Initiating Collision Scan ---");
        if (trackedEntities.size() < 2) {
            System.out.println("Not enough entities to scan for collisions.");
            System.out.println("--- Collision Scan Complete ---");
            return;
        }
        
        boolean riskFound = false;
        List<OrbitalEntity> toRemove = new ArrayList<>();
        List<OrbitalEntity> toAdd = new ArrayList<>();
        
        for (int i = 0; i < trackedEntities.size(); i++) {
            for (int j = i + 1; j < trackedEntities.size(); j++) {
                OrbitalEntity e1 = trackedEntities.get(i);
                OrbitalEntity e2 = trackedEntities.get(j);
                
                double distance = e1.calculateDistance(e2);
                if (distance < COLLISION_THRESHOLD) {
                    riskFound = true;
                    try {
                        handleCollisionWarning(e1, e2, distance);
                    } catch (CollisionImminentException ex) {
                        System.out.println("CRITICAL ALERT: " + ex.getMessage());
                        attemptEvasion(e1, toRemove, toAdd);
                        attemptEvasion(e2, toRemove, toAdd);
                    }
                }
            }
        }
        
        // Apply modifications after iteration to prevent issues with list shifting
        trackedEntities.removeAll(toRemove);
        trackedEntities.addAll(toAdd);
        
        if (!riskFound) {
            System.out.println("No collision risks detected.");
        }
        System.out.println("--- Collision Scan Complete ---");
    }
    
    private void handleCollisionWarning(OrbitalEntity e1, OrbitalEntity e2, double distance) throws CollisionImminentException {
        throw new CollisionImminentException("Objects " + e1.getId() + " and " + e2.getId() + " are too close! Distance: " + distance);
    }
    
    private void attemptEvasion(OrbitalEntity entity, List<OrbitalEntity> toRemove, List<OrbitalEntity> toAdd) {
        if (entity instanceof ActiveSatellite) {
            ActiveSatellite sat = (ActiveSatellite) entity;
            try {
                sat.evade(15.0, 15.0, 0); // basic evade maneuver
            } catch (FuelDepletedException e) {
                if (!toRemove.contains(sat)) {
                    System.out.println("Failed to evade for " + sat.getId() + ": " + e.getMessage());
                    System.out.println("Satellite " + sat.getId() + " is now considered DEBRIS.");
                    
                    sat.shutdown();
                    toRemove.add(sat);
                    
                    String newId = "DEB<-SAT-" + String.format("%04d", (int)(Math.random() * 10000));
                    SpaceDebris deadSat = new SpaceDebris(newId, sat.getX(), sat.getY(), sat.getZ(), 500.0);
                    toAdd.add(deadSat);
                }
            }
        } else {
            System.out.println("Cannot maneuver debris: " + entity.getId());
        }
    }
    
    private void printStatus() {
        System.out.println("\n--- System Status ---");
        System.out.println("Total entities currently tracked in orbit: " + trackedEntities.size());
        // Polymorphism via dynamic method dispatch
        for (OrbitalEntity entity : trackedEntities) {
            entity.transmitSignal();
        }
        System.out.println("---------------------");
    }
    
    private void removeSatellite(Scanner scanner) {
        System.out.println("\n--- Active Satellites ---");
        boolean found = false;
        for (OrbitalEntity entity : trackedEntities) {
            if (entity instanceof ActiveSatellite) {
                System.out.println("ID: " + entity.getId() + " | Position: (" + entity.getX() + ", " + entity.getY() + ", " + entity.getZ() + ")");
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("No satellites to remove.");
            return;
        }
        
        System.out.print("Enter Satellite ID to remove (e.g. SAT-Alpha): ");
        String idToRemove = scanner.nextLine().trim();
        if (!idToRemove.toUpperCase().startsWith("SAT-")) {
            idToRemove = "SAT-" + idToRemove;
        }
        
        OrbitalEntity toRemove = null;
        for (OrbitalEntity entity : trackedEntities) {
            if (entity instanceof ActiveSatellite && entity.getId().equals(idToRemove)) {
                toRemove = entity;
                break;
            }
        }
        
        if (toRemove != null) {
            ((ActiveSatellite) toRemove).shutdown();
            trackedEntities.remove(toRemove);
            System.out.println("Satellite " + idToRemove + " removed successfully.");
        } else {
            System.out.println("Satellite with ID " + idToRemove + " not found.");
        }
    }

    private void removeDebris(Scanner scanner) {
        System.out.println("\n--- Tracked Debris ---");
        boolean found = false;
        for (OrbitalEntity entity : trackedEntities) {
            if (entity instanceof SpaceDebris) {
                System.out.println("ID: " + entity.getId() + " | Position: (" + entity.getX() + ", " + entity.getY() + ", " + entity.getZ() + ")");
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("No debris to remove.");
            return;
        }
        
        System.out.print("Enter Debris ID to remove (e.g. DEBRIS-Alpha): ");
        String idToRemove = scanner.nextLine().trim();
        if (!idToRemove.toUpperCase().startsWith("DEBRIS-")) {
            idToRemove = "DEBRIS-" + idToRemove;
        }
        
        OrbitalEntity toRemove = null;
        for (OrbitalEntity entity : trackedEntities) {
            if (entity instanceof SpaceDebris && entity.getId().equals(idToRemove)) {
                toRemove = entity;
                break;
            }
        }
        
        if (toRemove != null) {
            trackedEntities.remove(toRemove);
            System.out.println("Debris " + idToRemove + " removed successfully.");
        } else {
            System.out.println("Debris with ID " + idToRemove + " not found.");
        }
    }
    
    private void shutdownSystem() {
        System.out.println("Shutting down Ground Control...");
        systemRunning = false;
        
        // Stop threads
        for (OrbitalEntity entity : trackedEntities) {
            if (entity instanceof ActiveSatellite) {
                ((ActiveSatellite) entity).shutdown();
            }
        }
        System.out.println("System terminated.");
    }
}
