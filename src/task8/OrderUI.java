package task8;

import java.util.Scanner;

// Интерфейс отвечает только за меню, ввод и вывод.
public class OrderUI {
    private static final String RAW_STREAM =
            " ЗАКАЗ-1234-567 ; ЦЕНА: 4500 РУБ. ; # иВАН иванов_ // "
            + "заказ-9999-000 ; цена: 150 руб. ; петр ПЕТРОВ // "
            + "КРИВАЯ_СТРОКА_БРАК // "
            + "##ЗАКАЗ-5555-444 ; ЦЕНА: 12400 РУБ. ; сиДОР сидоров++ // "
            + "ЗАКАЗ-1000-001 ##; ЦЕНА: 200 РУБ. ; анна СМИРНОВА // "
            + "ЗАКАЗ-1000-002 ; ##ЦЕНА: 350 РУБ. ; # оЛЬГА   петрова_ // "
            + "ЗАКАЗ-1000-003 ; ЦЕНА: 900 РУБ. ++; сергей ИВАНОВ // "
            + "ЗАКАЗ-1000-004 ; ЦЕНА: 1200 РУБ. ; елена СОКОЛОВА // "
            + "ЗАКАЗ-1000-005 ; +ЦЕНА: 80 РУБ. ; пАВЕЛ морозов // "
            + "+ЗАКАЗ-1000-006 ; ЦЕНА: 600 РУБ. ; мария ВОЛКОВА // "
            + "ЗАКАЗ-1000-007 ; Цена: 710 РУБ. ; дмитрий ПОПОВ // "
            + "ЗАКаз-12-345 ; ЦЕНА: 100 РУБ. ; неверный номер // "
            + "ЗАКАЗ-1000-008 ; ЦЕНА: много РУБ. ; неверная цена";

    private final OrderAnalyzer analyzer = new OrderAnalyzer();

    public void start() {
        String stream = "";
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                showMenu();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String choice = scanner.nextLine().strip();
                switch (choice) {
                    case "1" -> {
                        stream = RAW_STREAM;
                        printResult(analyzer.initialize());
                    }
                    case "2" -> printResult(analyzer.processStream(stream));
                    case "3" -> printResult(analyzer.buildReport());
                    case "0" -> running = false;
                    default -> System.out.println("Введите номер пункта от 0 до 3.");
                }
            }
        }
    }

    private void showMenu() {
        System.out.println("\n--- СИСТЕМА ОБРАБОТКИ СТРОКОВЫХ ДАННЫХ ---");
        System.out.println("1. Инициализировать систему (загрузить данные)");
        System.out.println("2. Обработать текстовый конвейер");
        System.out.println("3. Сгенерировать и вывести финальный отчет");
        System.out.println("0. Выход");
        System.out.print("Выбор: ");
    }

    private void printResult(OperationResult result) {
        if (!result.isSuccess()) {
            System.out.print("Ошибка: ");
        }
        System.out.println(result.message());
    }
}
