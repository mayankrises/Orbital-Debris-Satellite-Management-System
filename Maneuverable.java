public interface Maneuverable {
    void evade(double deltaX, double deltaY, double deltaZ) throws FuelDepletedException;
}
