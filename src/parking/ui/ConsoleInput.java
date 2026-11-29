package parking.ui;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Ввод с клавиатуры: только чтение и разбор, без бизнес-логики.
 *
 * <p>Контракт: {@code docs/parking/files/12-ConsoleInput.md}
 */
public class ConsoleInput {

    private final Scanner scanner = new Scanner(System.in);

    /** Читает строку и обрезает пробелы. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Ввод завершён");
        }
        return scanner.nextLine().trim();
    }

    /** Читает целое число, переспрашивая на мусоре. */
    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно целое число.");
            }
        }
    }
}
