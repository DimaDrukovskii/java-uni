package task6.model;

public class Pedals {
    private static final int MIN_RPM = 0;
    private static final int MAX_RPM = 150;
    private static final int DEFAULT_RPM = 60;

    private int rpm;

    public Pedals() {
        this(DEFAULT_RPM);
    }

    public Pedals(int rpm) {
        setRpm(rpm);
    }

    public int getRpm() {
        return rpm;
    }

    public void setRpm(int rpm) {
        this.rpm = Math.max(MIN_RPM, Math.min(MAX_RPM, rpm));
    }
}
