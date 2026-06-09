public abstract class OrbitalEntity {
    private String id;
    private double x, y, z;
    
    // static variable
    protected static int totalEntitiesInOrbit = 0;
    
    public OrbitalEntity(String id, double x, double y, double z) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        totalEntitiesInOrbit++;
    }
    
    // Abstract method
    public abstract void transmitSignal();
    
    // Getters and Setters (Encapsulation)
    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    
    public void setPosition(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public double calculateDistance(OrbitalEntity other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + 
                         Math.pow(this.y - other.y, 2) + 
                         Math.pow(this.z - other.z, 2));
    }
    
    public static int getTotalEntities() {
        return totalEntitiesInOrbit;
    }
}
