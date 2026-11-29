package task6.model;

public enum Load {
    LOW(0.2),
    MEDIUM(0.3),
    HIGH(0.4);

    private final double speedFactor;

    Load(double speedFactor) {
        this.speedFactor = speedFactor;
    }

    public double getSpeedFactor() {
        return speedFactor;
    }
}