package task6.ui;

import task6.model.Display;
import task6.model.DisplayMode;
import task6.model.Handlebar;
import task6.model.Load;
import task6.model.OperationResult;
import task6.model.Pedals;
import task6.model.Tire;
import task6.model.Trainer;
import task6.test.TrainerTest;
import task6.model.Wheel;

import java.util.Scanner;

public class TrainerUI {
    private final Scanner scanner = new Scanner(System.in);
    private final Display display = new Display();
    private Trainer trainer; // null, пока пользователь не создал тренажёр

    public void start() {
        boolean running = true;
        while (running) {
            display.showMenu();
            int choice = readInt("Выбор: ");
            switch (choice) {
                case 1 -> createTrainer();
                case 2 -> startWorkout();
                case 3 -> changeLoad();
                case 4 -> showDistance();
                case 5 -> TrainerTest.runAll();
                case 6 -> replacePart();
                case 0 -> running = false;
                default -> System.out.println("Такого пункта нет.");
            }
        }
        scanner.close();
    }

    // Сборка: каждый параметр спрашивается отдельно, сочетание проверяется до создания.
    private void createTrainer() {
        int diameter = readIntInRange("Диаметр колеса, дюймы (10-40): ",
                Trainer.MIN_WHEEL_INCH, Trainer.MAX_WHEEL_INCH);
        int count = readIntInRange("Количество колёс (1-2): ",
                Trainer.MIN_WHEEL_COUNT, Trainer.MAX_WHEEL_COUNT);
        int rpm = readIntInRange("Обороты педалей, об/мин (0-150): ", 0, 150);

        Load[] loads = Load.values();
        display.showLoadMenu(loads);
        int loadNumber = readIntInRange("Номер нагрузки (руль): ", 1, loads.length);

        Tire[] tires = Tire.values();
        display.showTireMenu(tires);
        int tireNumber = readIntInRange("Номер покрышек: ", 1, tires.length);

        DisplayMode[] modes = DisplayMode.values();
        display.showDisplayMenu(modes);
        int modeNumber = readIntInRange("Номер дисплея: ", 1, modes.length);

        Trainer.Builder builder = new Trainer.Builder()
                .wheel(new Wheel(diameter, count))
                .rpm(rpm)
                .load(loads[loadNumber - 1])
                .tire(tires[tireNumber - 1])
                .displayMode(modes[modeNumber - 1]);

        Trainer.BuildResult result = builder.buildResult();
        if (!result.result().isSuccess()) {
            display.showError(result.result());
            return;
        }
        trainer = result.trainer();
        display.showTrainerCreated(diameter);
    }

    private void startWorkout() {
        if (!isCreated()) {
            return;
        }
        int minutes = readInt("Минут тренировки: ");
        display.showWorkout(trainer.startWorkout(minutes), minutes, trainer.getLoad());
    }

    private void changeLoad() {
        if (!isCreated()) {
            return;
        }
        Load[] levels = Load.values();
        display.showLoadMenu(levels);
        int number = readInt("Номер нагрузки: ");
        Load chosen = (number >= 1 && number <= levels.length) ? levels[number - 1] : null;
        display.showLoadChanged(trainer.changeLoad(chosen), chosen);
    }

    // Замена детали после сборки. Пустую деталь заменить нельзя.
    private void replacePart() {
        if (!isCreated()) {
            return;
        }
        display.showPartMenu();
        int part = readIntInRange("Какую деталь заменить (1-3): ", 1, 3);
        OperationResult result;
        switch (part) {
            case 1 -> {
                int rpm = readIntInRange("Обороты педалей, об/мин (0-150): ", 0, 150);
                result = trainer.replacePedals(new Pedals(rpm));
            }
            case 2 -> {
                Load[] loads = Load.values();
                display.showLoadMenu(loads);
                int n = readIntInRange("Номер нагрузки (руль): ", 1, loads.length);
                Load load = loads[n - 1];
                result = trainer.replaceHandlebar(new Handlebar(load));
            }
            default -> {
                DisplayMode[] modes = DisplayMode.values();
                display.showDisplayMenu(modes);
                int n = readIntInRange("Номер дисплея: ", 1, modes.length);
                result = trainer.replaceDisplay(new Display(modes[n - 1]));
            }
        }
        display.showResult(result);
    }

    private void showDistance() {
        if (!isCreated()) {
            return;
        }
        trainer.showDistance();
    }

    private boolean isCreated() {
        if (trainer == null) {
            display.showNoTrainer();
            return false;
        }
        return true;
    }

    // Переспрашивает, пока число не попадёт в диапазон.
    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Ошибка: введите число от " + min + " до " + max + ".");
        }
    }

    // Переспрашивает, пока пользователь не введёт целое число.
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.exit(0);
            }
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            }
        }
    }
}