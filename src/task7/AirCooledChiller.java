package task7;

public class AirCooledChiller extends WaterChiller {
    private int activeFans;
    private double outdoorTemperature;
    private boolean fansReversed;

    public static OperationResult<AirCooledChiller> create(
            String serial,
            int activeFans,
            double outdoorTemperature
    ) {
        OperationResult<Void> serialCheck = validateSerialNumber(serial);
        if (!serialCheck.success()) {
            return OperationResult.failure(serialCheck.message());
        }
        if (activeFans < 0) {
            return OperationResult.failure("Количество вентиляторов не может быть отрицательным.");
        }
        if (!Double.isFinite(outdoorTemperature)) {
            return OperationResult.failure("Наружная температура должна быть конечным числом.");
        }
        return OperationResult.success(
                "Воздушный чиллер создан.",
                new AirCooledChiller(serial, activeFans, outdoorTemperature)
        );
    }

    private AirCooledChiller(
            String serial,
            int activeFans,
            double outdoorTemperature
    ) {
        super(serial, PressureStatus.NORMAL);


        this.activeFans = activeFans;
        this.outdoorTemperature = outdoorTemperature;
    }

    @Override
    public String getTypeName() {
        return "Чиллер воздушного охлаждения";
    }

    @Override
    public OperationResult<Void> performCooling() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        if (activeFans == 0) {
            return new OperationResult<Void>(false, "Нет активных вентиляторов.");
        }

        if (fansReversed) {
            return new OperationResult<Void>(
                    false,
                    "Охлаждение при включённом реверсе вентиляторов невозможно."
            );
        }

        return new OperationResult<Void>(
                true,
                "Воздушный чиллер охлаждает конденсатор осевыми вентиляторами."
        );
    }

    public OperationResult<Void> reverseFans() {
        OperationResult<Void> preparation = prepareForCoolingOperation();
        if (!preparation.success()) {
            return preparation;
        }

        if (activeFans == 0) {
            return new OperationResult<Void>(
                    false,
                    "Реверс невозможен: нет активных вентиляторов."
            );
        }

        if (fansReversed) {
            fansReversed = false;
            return new OperationResult<Void>(
                    true,
                    "Обычное направление вращения вентиляторов восстановлено."
            );
        }

        fansReversed = true;
        return new OperationResult<Void>(
                true,
                "Реверс вентиляторов включён для очистки радиаторов."
        );
    }

    @Override
    public OperationResult<Void> stopCooling() {
        fansReversed = false;
        return super.stopCooling();
    }

    @Override
    public OperationResult<Void> ventPressure() {
        fansReversed = false;
        return super.ventPressure();
    }

    @Override
    public OperationResult<Void> markHighPressure() {
        fansReversed = false;
        return super.markHighPressure();
    }

    public OperationResult<Void> setActiveFans(int count) {
        if (count < 0) {
            return new OperationResult<Void>(
                    false,
                    "Количество вентиляторов не может быть отрицательным."
            );
        }

        activeFans = count;
        return new OperationResult<Void>(
                true,
                "Количество активных вентиляторов обновлено."
        );
    }

    public OperationResult<Void> setOutdoorTemperature(double value) {
        if (!Double.isFinite(value)) {
            return new OperationResult<Void>(
                    false,
                    "Наружная температура должна быть конечным числом."
            );
        }

        outdoorTemperature = value;
        return new OperationResult<Void>(true, "Наружная температура обновлена.");
    }


    @Override
    public String toString() {
        return super.toString()
                + " Вентиляторы=" + activeFans
                + ", наружная температура=" + outdoorTemperature + " °C"
                + ", реверс вентиляторов=" + (fansReversed ? "включён" : "выключен");
    }
}
