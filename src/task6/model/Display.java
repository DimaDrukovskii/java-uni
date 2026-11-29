package task6.model;

import java.util.Objects;

public class Display {
    private final DisplayMode mode;

    public Display() {
        this(DisplayMode.BRIEF);
    }

    public Display(DisplayMode mode) {
        this.mode = Objects.requireNonNull(mode, "Нет режима дисплея");
    }

    public void showMenu() {
        System.out.println();
        System.out.println("=== ВЕЛОТРЕНАЖЁР ===");
        System.out.println("1. Создать тренажёр");
        System.out.println("2. Начать тренировку");
        System.out.println("3. Изменить нагрузку");
        System.out.println("4. Вывести пройденное расстояние");
        System.out.println("5. Проверить функционал");
        System.out.println("6. Заменить деталь");
        System.out.println("0. Выход");
    }

    public void showPartMenu() {
        System.out.println("1. Педали");
        System.out.println("2. Руль");
        System.out.println("3. Дисплей");
    }

    public void showLoadMenu(Load[] levels) {
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + titleOf(levels[i]));
        }
    }

    public void showTireMenu(Tire[] tires) {
        for (int i = 0; i < tires.length; i++) {
            System.out.println((i + 1) + ". " + tireTitle(tires[i]));
        }
    }

    public void showDisplayMenu(DisplayMode[] modes) {
        for (int i = 0; i < modes.length; i++) {
            System.out.println((i + 1) + ". " + modeTitle(modes[i]));
        }
    }

    public void showTrainerCreated(int diameter) {
        System.out.println("Тренажёр создан: колесо " + diameter + "\", дисплей: " + modeTitle(mode) + ".");
    }

    public void showNoTrainer() {
        System.out.println("Сначала создайте тренажёр (пункт 1).");
    }

    public void showWorkout(OperationResult result, int minutes, Load load) {
        if (result.isSuccess()) {
            System.out.println("Тренировка завершена: " + minutes + " мин., нагрузка: " + titleOf(load));
        } else {
            showError(result);
        }
    }

    public void showLoadChanged(OperationResult result, Load load) {
        if (result.isSuccess()) {
            System.out.println("Нагрузка изменена: " + titleOf(load));
        } else {
            showError(result);
        }
    }

    // Значения км и м приходят готовыми из Trainer. Здесь только выбор формата вывода.
    public void showDistance(double km, double meters) {
        if (mode == DisplayMode.DETAILED) {
            System.out.printf("Пройдено: %.2f км (%.0f м)%n", km, meters);
        } else {
            System.out.printf("Пройдено: %.2f км%n", km);
        }
    }

    public void showResult(OperationResult result) {
        System.out.println(messageFor(result.getStatus()));
    }

    public void showError(OperationResult result) {
        System.out.println(messageFor(result.getStatus()));
    }

    private String titleOf(Load load) {
        return switch (load) {
            case LOW -> "Низкая";
            case MEDIUM -> "Средняя";
            case HIGH -> "Высокая";
        };
    }

    private String tireTitle(Tire tire) {
        return switch (tire) {
            case ECONOMY -> "Экономичные";
            case STANDARD -> "Стандартные";
            case PREMIUM -> "Премиум";
        };
    }

    private String modeTitle(DisplayMode m) {
        return switch (m) {
            case BRIEF -> "краткий";
            case DETAILED -> "подробный";
        };
    }

    private String messageFor(OperationResult.Status status) {
        return switch (status) {
            case OK -> "Готово.";
            case TIME_NOT_POSITIVE -> "Ошибка: время тренировки должно быть больше 0 мин.";
            case PEDALS_STOPPED -> "Ошибка: педали не вращаются, тренировка не засчитана.";
            case LOAD_MISSING -> "Ошибка: нагрузка не выбрана.";
            case PART_MISSING -> "Ошибка: деталь не выбрана (пустая деталь не принимается).";
            case WHEEL_COUNT_INVALID -> "Ошибка: количество колёс должно быть от "
                    + Trainer.MIN_WHEEL_COUNT + " до " + Trainer.MAX_WHEEL_COUNT + ".";
            case WHEEL_DIAMETER_INVALID -> "Ошибка: диаметр колеса должен быть от "
                    + Trainer.MIN_WHEEL_INCH + " до " + Trainer.MAX_WHEEL_INCH + " дюймов.";
            case PARTS_INCOMPATIBLE -> "Ошибка: детали не совместимы (колесо меньше "
                    + Trainer.MIN_COMPAT_WHEEL_INCH + "\" не подходит для высокой нагрузки).";
        };
    }
}