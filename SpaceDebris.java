public class SpaceDebris extends OrbitalEntity {
    private double mass;
    
    public SpaceDebris(String id, double x, double y, double z, double mass) {
        super(id, x, y, z);
        this.mass = mass;
    }
    
    @Override
    public void transmitSignal() {
        // Space debris cannot transmit signal, but we can radar ping it
        System.out.println("[Radar Ping] Debris " + getId() + " detected at (" + getX() + ", " + getY() + ", " + getZ() + "). Mass: " + mass + "kg");
    }
}
