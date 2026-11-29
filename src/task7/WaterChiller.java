package task7;

public abstract class WaterChiller {
    private final String circuitSerialNumber;
    private boolean cooling;
    private PressureStatus pressureStatus;

    protected WaterChiller(
            String circuitSerialNumber,
            PressureStatus pressureStatus
    ) {
        this.circuitSerialNumber = circuitSerialNumber;
        this.pressureStatus = pressureStatus == null
                ? PressureStatus.NORMAL
                : pressureStatus;
    }

    protected static OperationResult<Void> validateSerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.isBlank()) {
            return OperationResult.failure(
                    "Заводской номер контура не может быть пустым."
            );
        }
        return OperationResult.success("Заводской номер проверен.");
    }

    public abstract OperationResult<Void> performCooling();

    public abstract String getTypeName();

    public OperationResult<Void> startCooling() {
        if (pressureStatus == PressureStatus.HIGH_ALERT) {
            return new OperationResult<Void>(
                    false,
                    "Контур " + circuitSerialNumber
                            + ": высокое давление. Сначала выполните сброс."
            );
        }

        if (cooling) {
            return new OperationResult<Void>(true, "Контур уже работает.");
        }

        cooling = true;
        return new OperationResult<Void>(true, "Контур охлаждения запущен.");
    }

    public OperationResult<Void> stopCooling() {
        if (!cooling) {
            return new OperationResult<Void>(true, "Контур уже остановлен.");
        }

        cooling = false;
        return new OperationResult<Void>(true, "Контур охлаждения остановлен.");
    }

    public OperationResult<Void> ventPressure() {
        cooling = false;
        pressureStatus = PressureStatus.NORMAL;

        return new OperationResult<Void>(
                true,
                "Аварийный сброс выполнен. Контур остановлен, "
                        + "давление нормализовано."
        );
    }

    protected OperationResult<Void> prepareForCoolingOperation() {
        if (pressureStatus == PressureStatus.HIGH_ALERT) {
            return startCooling();
        }

        if (!cooling) {
            return startCooling();
        }

        return new OperationResult<Void>(true, "Контур готов к работе.");
    }

    public OperationResult<Void> markHighPressure() {
        pressureStatus = PressureStatus.HIGH_ALERT;
        cooling = false;

        return new OperationResult<Void>(
                true,
                "Зафиксировано повышенное давление. Контур аварийно остановлен."
        );
    }

    public String getCircuitSerialNumber() {
        return circuitSerialNumber;
    }

    public boolean isCooling() {
        return cooling;
    }

    public PressureStatus getPressureStatus() {
        return pressureStatus;
    }

    protected String commonStatus() {
        String circulationStatus = cooling ? "включена" : "выключена";

        return "№ контура=" + circuitSerialNumber
                + ", циркуляция=" + circulationStatus
                + ", давление=" + pressureStatus;
    }

    @Override
    public String toString() {
        return getTypeName() + " {" + commonStatus() + "}";
    }
}
