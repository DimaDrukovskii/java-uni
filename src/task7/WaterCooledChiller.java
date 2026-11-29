package task7;

public class WaterCooledChiller extends WaterChiller {
    private double inletWaterTemperature;
    private double condenserFoulingPercent;

    public static OperationResult<WaterCooledChiller> create(
            String serial,
            double inletWaterTemperature,
            double foulingPercent
    ) {
        OperationResult<Void> serialCheck = validateSerialNumber(serial);
        if (!serialCheck.success()) {
            return OperationResult.failure(serialCheck.message());
        }
        if (!Double.isFinite(inletWaterTemperature)) {
            return OperationResult.failure("Температура воды должна быть конечным числом.");
        }
        if (!Double.isFinite(foulingPercent) || foulingPercent < 0 || foulingPercent > 100) {
            return OperationResult.failure("Загрязнение должно быть от 0 до 100%.");
        }
        return OperationResult.success(
                "Водяной чиллер создан.",
                new WaterCooledChiller(serial, inletWaterTemperature, foulingPercent)
        );
    }

    private WaterCooledChiller(
            String serial,
            double inletWaterTemperature,
            double foulingPercent
    ) {
        super(serial, PressureStatus.NORMAL);


        this.inletWaterTemperature = inletWaterTemperature;
        this.condenserFoulingPercent = foulingPercent;
    }

    private boolean isValidTemperature(double value) {
        return Double.isFinite(value);
    }

    private boolean isValidFouling(double value) {
        return Double.isFinite(value)
                && value >= 0
                && value <= 100;
    }

    @Override
    public String getTypeName() {
        return "Чиллер водяного охлаждения";
    }

    @Override
    public OperationResult<Void> performCooling() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        return new OperationResult<Void>(
                true,
                "Водяной чиллер отводит тепло через кожухотрубный теплообменник."
        );
    }

    public OperationResult<Void> flushCondenserTubes() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        condenserFoulingPercent = Math.max(
                0,
                condenserFoulingPercent - 35
        );

        return new OperationResult<Void>(
                true,
                "Гидродинамическая промывка завершена. Загрязнение: "
                        + condenserFoulingPercent
                        + "%."
        );
    }

    public OperationResult<Void> setInletWaterTemperature(double value) {
        if (!isValidTemperature(value)) {
            return new OperationResult<Void>(
                    false,
                    "Температура должна быть конечным числом."
            );
        }

        inletWaterTemperature = value;
        return new OperationResult<Void>(true, "Температура воды обновлена.");
    }

    public OperationResult<Void> setCondenserFoulingPercent(double value) {
        if (!isValidFouling(value)) {
            return new OperationResult<Void>(
                    false,
                    "Загрязнение должно быть от 0 до 100%."
            );
        }

        condenserFoulingPercent = value;
        return new OperationResult<Void>(true, "Степень загрязнения обновлена.");
    }


    @Override
    public String toString() {
        return super.toString()
                + " Вода на входе=" + inletWaterTemperature + " °C"
                + ", загрязнение=" + condenserFoulingPercent + "%";
    }
}
