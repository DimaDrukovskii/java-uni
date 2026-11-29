package task2;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Контроль скачков напряжения");
        System.out.println("Вводите значения напряжения по одному.");
        System.out.println("Для завершения ввода введите 0.");

        int dangerousSpikes = 0;
        boolean criticalDrop = false;
        boolean hasPrevious = false; // есть ли у нас предыдущее значение для сравнения
        int previousVoltage = 0;

        while (true) {
            System.out.print("Введите напряжение: ");
            int voltage = scanner.nextInt();

            if (voltage == 0) {
                break; // окончание ввода
            }
            if (voltage < 180) {
                criticalDrop = true; // Критическое падение
            }
            if (hasPrevious) {
                int deviationFromNominal = Math.abs(voltage - 220);
                int deviationFromPrevious = Math.abs(voltage - previousVoltage);

                boolean isNominalDeviationDangerous = deviationFromNominal > 22; // 10% от 220
                boolean isJumpTooLarge = deviationFromPrevious > 30;

                if (isNominalDeviationDangerous && isJumpTooLarge) {
                    dangerousSpikes++;
                }
            }
            previousVoltage = voltage;
            hasPrevious = true;
        }

        String criticalText = criticalDrop ? "да" : "нет";
        System.out.println("Опасных скачков: " + dangerousSpikes + ", Критическое падение: " + criticalText);
    }
}