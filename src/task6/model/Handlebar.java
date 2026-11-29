package task6.model;

public class Handlebar {
    private static final Load DEFAULT_LOAD = Load.MEDIUM;

    private Load load;

    public Handlebar() {
        this(DEFAULT_LOAD);
    }

    public Handlebar(Load load) {
        this.load = normalize(load);
    }

    public Load getLoad() {
        return load;
    }

    public void setLoad(Load load) {
        this.load = normalize(load);
    }

    private static Load normalize(Load load) {
        return load != null ? load : DEFAULT_LOAD;
    }
}
