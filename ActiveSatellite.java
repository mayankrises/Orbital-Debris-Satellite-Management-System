public class ActiveSatellite extends OrbitalEntity implements Maneuverable, Runnable {
    private PropulsionSystem propulsion; // HAS-A relationship
    private boolean isActive;
    
    // Constructor Overloading
    public ActiveSatellite(String id, double x, double y, double z, double initialFuel) {
        super(id, x, y, z); // super keyword
        this.propulsion = new PropulsionSystem(initialFuel);
        this.isActive = true;
    }
    
    // Overriding abstract method
    @Override
    public void transmitSignal() {
        System.out.println("[Telemetry] Satellite " + getId() + " at (" + getX() + ", " + getY() + ", " + getZ() + "). Fuel: " + propulsion.getFuelLevel());
    }
    
    // Implementing interface method
    @Override
    public void evade(double deltaX, double deltaY, double deltaZ) throws FuelDepletedException {
        System.out.println("Warning: " + getId() + " is initiating evasive maneuvers...");
        double fuelRequired = Math.abs(deltaX) + Math.abs(deltaY) + Math.abs(deltaZ);
        propulsion.consumeFuel(fuelRequired);
        
        // Update position using encapsulation setters
        setPosition(getX() + deltaX, getY() + deltaY, getZ() + deltaZ);
        System.out.println("Evasion successful. New position: (" + getX() + ", " + getY() + ", " + getZ() + ")");
    }
    
    // Multithreading simulation
    @Override
    public void run() {
        try {
            while (isActive) {
                // Sleep for 15 seconds
                Thread.sleep(15000); 
                
                // Print a background message to prove the thread is running independently of the main menu
                if (isActive) {
                    System.out.println("\n[Async Thread] Satellite " + getId() + " is actively monitoring orbit in the background...");
                    System.out.print("Enter command: "); // Reprint prompt so it doesn't break the user's typing flow
                }
            }
        } catch (InterruptedException e) {
            System.out.println("Satellite " + getId() + " communication lost.");
        }
    }
    
    public void shutdown() {
        this.isActive = false;
    }
}
