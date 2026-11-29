package task7;

public class AbsorptionChiller extends WaterChiller {
    private double lithiumBromideConcentration;
    private double hotWaterTemperature;

    public static OperationResult<AbsorptionChiller> create(
            String serial,
            double concentration,
            double hotWaterTemperature
    ) {
        OperationResult<Void> serialCheck = validateSerialNumber(serial);
        if (!serialCheck.success()) {
            return OperationResult.failure(serialCheck.message());
        }
        if (!Double.isFinite(concentration) || concentration < 0 || concentration > 100) {
            return OperationResult.failure("Концентрация должна быть от 0 до 100%.");
        }
        if (!Double.isFinite(hotWaterTemperature)) {
            return OperationResult.failure("Температура горячей воды должна быть конечным числом.");
        }
        return OperationResult.success(
                "Абсорбционный чиллер создан.",
                new AbsorptionChiller(serial, concentration, hotWaterTemperature)
        );
    }

    private AbsorptionChiller(
            String serial,
            double concentration,
            double hotWaterTemperature
    ) {
        super(serial, PressureStatus.NORMAL);


        this.lithiumBromideConcentration = concentration;
        this.hotWaterTemperature = hotWaterTemperature;
    }

    @Override
    public String getTypeName() {
        return "Абсорбционный чиллер";
    }

    @Override
    public OperationResult<Void> performCooling() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        return new OperationResult<Void>(
                true,
                "Абсорбционный цикл использует тепловую энергию для охлаждения."
        );
    }

    public OperationResult<Void> regenerateAbsorbent() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        lithiumBromideConcentration = Math.min(
                100,
                lithiumBromideConcentration + 2
        );

        return new OperationResult<Void>(
                true,
                "Регенерация завершена. Концентрация раствора: "
                        + lithiumBromideConcentration
                        + "%."
        );
    }

    public OperationResult<Void> setLithiumBromideConcentration(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 100) {
            return new OperationResult<Void>(
                    false,
                    "Концентрация должна быть от 0 до 100%."
            );
        }

        lithiumBromideConcentration = value;
        return new OperationResult<Void>(true, "Концентрация раствора обновлена.");
    }

    public OperationResult<Void> setHotWaterTemperature(double value) {
        if (!Double.isFinite(value)) {
            return new OperationResult<Void>(
                    false,
                    "Температура должна быть конечным числом."
            );
        }

        hotWaterTemperature = value;
        return new OperationResult<Void>(true, "Температура источника обновлена.");
    }


    @Override
    public String toString() {
        return super.toString()
                + " LiBr=" + lithiumBromideConcentration + "%"
                + ", горячая вода=" + hotWaterTemperature + " °C";
    }
}
