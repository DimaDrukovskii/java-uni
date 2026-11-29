package task6.model;

public class Trainer {
    public record BuildResult(OperationResult result, Trainer trainer) { }

    private static final int REFERENCE_WHEEL_INCH = 28;
    // Допущение: для высокой нагрузки колесо должно быть не меньше 16 дюймов.
    public static final int MIN_COMPAT_WHEEL_INCH = 16;
    public static final int MIN_WHEEL_INCH = Wheel.MIN_DIAMETER_INCH;
    public static final int MAX_WHEEL_INCH = Wheel.MAX_DIAMETER_INCH;
    public static final int MIN_WHEEL_COUNT = Wheel.MIN_COUNT;
    public static final int MAX_WHEEL_COUNT = Wheel.MAX_COUNT;

    private Pedals pedals;
    private Handlebar handlebar;
    private Display display;
    private final Tire tire;
    private final Wheel wheel;
    private double totalDistanceKm;

    private Trainer(Builder builder) {
        this.pedals = builder.pedals;
        this.handlebar = builder.handlebar;
        this.display = builder.display;
        this.tire = builder.tire;
        this.wheel = builder.wheel;
    }

    public static class Builder {
        private Pedals pedals = new Pedals();
        private Handlebar handlebar = new Handlebar();
        private Display display = new Display();
        private Tire tire = Tire.STANDARD;
        private Wheel wheel = new Wheel(REFERENCE_WHEEL_INCH, 2);

        public Builder pedals(Pedals pedals) {
            this.pedals = pedals;
            return this;
        }

        public Builder handlebar(Handlebar handlebar) {
            this.handlebar = handlebar;
            return this;
        }

        public Builder display(Display display) {
            this.display = display;
            return this;
        }

        public Builder displayMode(DisplayMode mode) {
            this.display = new Display(mode);
            return this;
        }

        public Builder rpm(int rpm) {
            this.pedals = new Pedals(rpm);
            return this;
        }

        public Builder load(Load load) {
            this.handlebar = new Handlebar(load);
            return this;
        }

        public Builder tire(Tire tire) {
            this.tire = tire;
            return this;
        }

        public Builder wheel(Wheel wheel) {
            this.wheel = wheel;
            return this;
        }

        // Доменная операция: проверяет детали и собирает тренажёр только при допустимой конфигурации.
        public BuildResult buildResult() {
            if (pedals == null || handlebar == null || display == null || tire == null || wheel == null) {
                return new BuildResult(new OperationResult(OperationResult.Status.PART_MISSING), null);
            }
            if (handlebar.getLoad() == Load.HIGH && wheel.getDiameterInch() < MIN_COMPAT_WHEEL_INCH) {
                return new BuildResult(new OperationResult(OperationResult.Status.PARTS_INCOMPATIBLE), null);
            }
            return new BuildResult(new OperationResult(OperationResult.Status.OK), new Trainer(this));
        }

        public Trainer build() {
            BuildResult result = buildResult();
            if (!result.result().isSuccess()) {
                throw new IllegalArgumentException("Невозможно собрать тренажёр: " + result.result().getStatus());
            }
            return result.trainer();
        }
    }

    public OperationResult startWorkout(int minutes) {
        if (minutes <= 0) {
            return new OperationResult(OperationResult.Status.TIME_NOT_POSITIVE);
        }
        if (pedals.getRpm() == 0) {
            return new OperationResult(OperationResult.Status.PEDALS_STOPPED);
        }
        double wheelFactor = (double) wheel.getDiameterInch() / REFERENCE_WHEEL_INCH;
        double speedKmh = pedals.getRpm() * handlebar.getLoad().getSpeedFactor()
                * wheelFactor * tire.getRollingFactor();
        totalDistanceKm += speedKmh * minutes / 60.0;
        return new OperationResult(OperationResult.Status.OK);
    }

    public OperationResult changeLoad(Load load) {
        if (load == null) {
            return new OperationResult(OperationResult.Status.LOAD_MISSING);
        }
        handlebar.setLoad(load);
        return new OperationResult(OperationResult.Status.OK);
    }

    public OperationResult replacePedals(Pedals newPedals) {
        if (newPedals == null) {
            return new OperationResult(OperationResult.Status.PART_MISSING);
        }
        this.pedals = newPedals;
        return new OperationResult(OperationResult.Status.OK);
    }

    public OperationResult replaceHandlebar(Handlebar newHandlebar) {
        if (newHandlebar == null) {
            return new OperationResult(OperationResult.Status.PART_MISSING);
        }
        this.handlebar = newHandlebar;
        return new OperationResult(OperationResult.Status.OK);
    }

    public OperationResult replaceDisplay(Display newDisplay) {
        if (newDisplay == null) {
            return new OperationResult(OperationResult.Status.PART_MISSING);
        }
        this.display = newDisplay;
        return new OperationResult(OperationResult.Status.OK);
    }

    public void setRpm(int rpm) {
        pedals.setRpm(rpm);
    }

    // Пересчёт в метры делает модель, Display только выводит готовые значения.
    public double getTotalDistanceM() {
        return totalDistanceKm * 1000;
    }

    public void showDistance() {
        display.showDistance(totalDistanceKm, getTotalDistanceM());
    }

    public Load getLoad() {
        return handlebar.getLoad();
    }

    public int getRpm() {
        return pedals.getRpm();
    }

    public Tire getTire() {
        return tire;
    }

    public Wheel getWheel() {
        return wheel;
    }

    public double getTotalDistanceKm() {
        return totalDistanceKm;
    }
}