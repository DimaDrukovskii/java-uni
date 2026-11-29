package task9;

import task9.test.ParkingSelfTest;
import task9.ui.ParkingUI;

/**
 * Точка входа.
 *
 * <p>Обычный запуск — консольное меню. Запуск с аргументом {@code --test} —
 * только самопроверки, без меню: так тесты не мешают демонстрации.
 *
 * <p>Контракт: {@code docs/task9/files/15-Main.md}
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--test".equals(args[0])) {
            ParkingSelfTest.runAll();
            return;
        }
        new ParkingUI(SampleStream.RAW_STREAM).start();
    }
}
