package task7;

import java.util.Scanner;

/** Консольное меню управления чиллерами. */
public class ChillerUI {
    private static final int MAX_CHILLERS = 100;

    private final ChillerInput input = new ChillerInput(new Scanner(System.in));
    private final WaterChiller[] chillers = new WaterChiller[MAX_CHILLERS];
    private int chillerCount;

    public void start() {
        boolean running = true;

        while (running) {
            showMenu();
            int choice = input.readInt("Выбор: ");

            switch (choice) {
                case 0 -> running = false;
                case 1 -> createChiller();
                case 2 -> showAll();
                case 3 -> toggleCooling();
                case 4 -> performGroupCooling();
                case 5 -> performSpecificAction();
                case 6 -> ventPressure();
                case 7 -> markHighPressure();
                case 8 -> modifyChiller();
                default -> System.out.println("Неизвестная команда.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== УПРАВЛЕНИЕ ЧИЛЛЕРАМИ ===");
        System.out.println("1. Создать чиллер");
        System.out.println("2. Показать все");
        System.out.println("3. Запустить/остановить контур");
        System.out.println("4. Групповое охлаждение");
        System.out.println("5. Уникальное действие");
        System.out.println("6. Аварийный сброс давления");
        System.out.println("7. Зафиксировать высокое давление");
        System.out.println("8. Изменить параметр");
        System.out.println("0. Выход");
    }

    private void createChiller() {
        if (chillerCount == MAX_CHILLERS) {
            System.out.println("Достигнут лимит чиллеров.");
            return;
        }

        System.out.println("1. Водяной");
        System.out.println("2. Воздушный");
        System.out.println("3. Абсорбционный");

        int type = input.readInt("Тип: ");
        String serialNumber = input.readLine("Заводской номер контура: ");
        OperationResult<? extends WaterChiller> result = createByType(type, serialNumber);
        printResult(result);

        if (!result.success() || result.value() == null) {
            return;
        }

        chillers[chillerCount] = result.value();
        System.out.println("Создан объект №" + chillerCount);
        chillerCount++;
    }

    private OperationResult<? extends WaterChiller> createByType(int type, String serialNumber) {
        switch (type) {
            case 1:
                double inletTemperature = input.readDouble("Температура воды на входе, °C: ");
                double fouling = input.readDouble("Загрязнение теплообменника, %: ");
                return WaterCooledChiller.create(serialNumber, inletTemperature, fouling);
            case 2:
                int activeFans = input.readInt("Активные вентиляторы: ");
                double outdoorTemperature = input.readDouble("Наружная температура, °C: ");
                return AirCooledChiller.create(serialNumber, activeFans, outdoorTemperature);
            case 3:
                double concentration = input.readDouble("Концентрация LiBr, %: ");
                double hotWaterTemperature = input.readDouble("Температура горячей воды, °C: ");
                return AbsorptionChiller.create(serialNumber, concentration, hotWaterTemperature);
            default:
                return OperationResult.failure("Неизвестный тип чиллера.");
        }
    }

    private void showAll() {
        if (!hasChillers()) {
            return;
        }

        System.out.println("\n=== СОСТОЯНИЕ ЧИЛЛЕРОВ ===");
        for (int i = 0; i < chillerCount; i++) {
            System.out.println((i + 1) + ". " + chillers[i]);
        }
    }

    private void toggleCooling() {
        int index = chooseChiller();
        if (index == -1) {
            return;
        }

        WaterChiller chiller = chillers[index];
        OperationResult<?> result = chiller.isCooling()
                ? chiller.stopCooling()
                : chiller.startCooling();
        printResult(result);
    }

    private void performGroupCooling() {
        if (!hasChillers()) {
            return;
        }

        for (int i = 0; i < chillerCount; i++) {
            printResult(chillers[i].performCooling());
        }
    }

    private void performSpecificAction() {
        int index = chooseChiller();
        if (index == -1) {
            return;
        }

        WaterChiller chiller = chillers[index];
        if (chiller instanceof WaterCooledChiller) {
            printResult(((WaterCooledChiller) chiller).flushCondenserTubes());
        } else if (chiller instanceof AirCooledChiller) {
            printResult(((AirCooledChiller) chiller).reverseFans());
        } else if (chiller instanceof AbsorptionChiller) {
            printResult(((AbsorptionChiller) chiller).regenerateAbsorbent());
        }
    }

    private void ventPressure() {
        int index = chooseChiller();
        if (index != -1) {
            printResult(chillers[index].ventPressure());
        }
    }

    private void markHighPressure() {
        int index = chooseChiller();
        if (index != -1) {
            printResult(chillers[index].markHighPressure());
        }
    }

    private void modifyChiller() {
        int index = chooseChiller();
        if (index == -1) {
            return;
        }

        WaterChiller chiller = chillers[index];
        if (chiller instanceof WaterCooledChiller) {
            modifyWaterCooledChiller((WaterCooledChiller) chiller);
        } else if (chiller instanceof AirCooledChiller) {
            modifyAirCooledChiller((AirCooledChiller) chiller);
        } else if (chiller instanceof AbsorptionChiller) {
            modifyAbsorptionChiller((AbsorptionChiller) chiller);
        }
    }

    private void modifyWaterCooledChiller(WaterCooledChiller chiller) {
        System.out.println("1. Температура воды на входе");
        System.out.println("2. Загрязнение теплообменника");
        int field = input.readInt("Параметр: ");
        OperationResult<?> result;

        if (field == 1) {
            result = chiller.setInletWaterTemperature(
                    input.readDouble("Новая температура воды, °C: "));
        } else if (field == 2) {
            result = chiller.setCondenserFoulingPercent(
                    input.readDouble("Новое загрязнение, %: "));
        } else {
            System.out.println("Неизвестный параметр.");
            return;
        }
        printResult(result);
    }

    private void modifyAirCooledChiller(AirCooledChiller chiller) {
        System.out.println("1. Активные вентиляторы");
        System.out.println("2. Наружная температура");
        int field = input.readInt("Параметр: ");
        OperationResult<?> result;

        if (field == 1) {
            result = chiller.setActiveFans(
                    input.readInt("Новое количество вентиляторов: "));
        } else if (field == 2) {
            result = chiller.setOutdoorTemperature(
                    input.readDouble("Новая наружная температура, °C: "));
        } else {
            System.out.println("Неизвестный параметр.");
            return;
        }
        printResult(result);
    }

    private void modifyAbsorptionChiller(AbsorptionChiller chiller) {
        System.out.println("1. Концентрация LiBr");
        System.out.println("2. Температура горячей воды");
        int field = input.readInt("Параметр: ");
        OperationResult<?> result;

        if (field == 1) {
            result = chiller.setLithiumBromideConcentration(
                    input.readDouble("Новая концентрация, %: "));
        } else if (field == 2) {
            result = chiller.setHotWaterTemperature(
                    input.readDouble("Новая температура горячей воды, °C: "));
        } else {
            System.out.println("Неизвестный параметр.");
            return;
        }
        printResult(result);
    }

    private int chooseChiller() {
        if (!hasChillers()) {
            return -1;
        }

        showAll();
        int number = input.readInt("Номер объекта (1-" + chillerCount + "): ");

        if (number < 1 || number > chillerCount) {
            System.out.println("Неверный номер объекта.");
            return -1;
        }

        return number - 1;
    }

    private boolean hasChillers() {
        if (chillerCount > 0) {
            return true;
        }

        System.out.println("Сначала создайте чиллер.");
        return false;
    }

    private void printResult(OperationResult<?> result) {
        System.out.println(result.message());
    }
}
