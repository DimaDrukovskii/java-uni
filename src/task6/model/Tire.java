package task6.model;

public enum Tire {
    ECONOMY(0.95),
    STANDARD(1.0),
    PREMIUM(1.05);

    // Коэффициент качества покрышек: выше — меньше сопротивление, больше пройденный путь.
    private final double rollingFactor;

    Tire(double rollingFactor) {
        this.rollingFactor = rollingFactor;
    }

    public double getRollingFactor() {
        return rollingFactor;
    }
}