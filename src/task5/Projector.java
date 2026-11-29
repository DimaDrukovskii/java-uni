package task5;

public class Projector {
    private int lampHours;
    private int maxLampHours;
    private boolean isPoweredOn;

    private Projector(int maxHours) {
        maxLampHours = maxHours;
    }

    public static OperationResult create(int maxHours) {
        if (maxHours <= 0) {
            return new OperationResult(false, "Лимит должен быть > 0");
        }
        return new OperationResult(true, "Проектор создан", new Projector(maxHours));
    }

    public int getLampHours() {
        return lampHours;
    }

    public int getMaxLampHours() {
        return maxLampHours;
    }

    public boolean isPoweredOn() {
        return isPoweredOn;
    }

    public OperationResult setLampHours(int hours) {
        if (hours < 0) {
            return new OperationResult(false, "Ошибка: часы не могут быть отрицательными!");
        }
        lampHours = hours;
        return new OperationResult(true, "Наработка установлена: " + lampHours + " ч.");
    }

    public OperationResult togglePower() {
        isPoweredOn = !isPoweredOn;
        return new OperationResult(true, isPoweredOn ? "Проектор Включен." : "Проектор Выключен.");
    }

    public OperationResult runPresentation(int hours) {
        if (hours <= 0) {
            return new OperationResult(false, "Ошибка: количество часов должно быть больше 0.");
        }
        if (!isPoweredOn) {
            return new OperationResult(false, "Ошибка: проектор выключен, трансляция невозможна.");
        }
        if (lampHours + hours > maxLampHours) {
            return new OperationResult(false, "Критическая ошибка: ресурс лампы исчерпан, требуется замена.");
        }
        lampHours += hours;
        return new OperationResult(true, "Презентация завершена. Наработка лампы: " + lampHours + " ч.");
    }
}