public class PropulsionSystem {
    private double fuelLevel;
    
    public PropulsionSystem(double initialFuel) {
        this.fuelLevel = initialFuel;
    }
    
    public double getFuelLevel() {
        return fuelLevel;
    }
    
    public void consumeFuel(double amount) throws FuelDepletedException {
        if (fuelLevel - amount < 0) {
            throw new FuelDepletedException("Insufficient fuel for maneuver!");
        }
        fuelLevel -= amount;
    }
}
