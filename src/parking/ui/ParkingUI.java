package parking.ui;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import parking.model.CarOwner;
import parking.model.ParkingRecord;
import parking.model.PermitId;
import parking.service.ParkingService;
import parking.service.StatisticsService;
import parking.storage.OwnerRegistry;

/**
 * Консольное меню. Только ввод, вызов сервиса и печать — никаких правил.
 *
 * <p>Контракт: {@code docs/parking/files/13-ParkingUI.md}
 */
public class ParkingUI {

    private final ConsoleInput input = new ConsoleInput();
    private final String rawStream;
    private final OwnerRegistry registry = OwnerRegistry.demo();
    private final ParkingService service = new ParkingService(registry);
    private final StatisticsService statistics = new StatisticsService();

    private String loadedStream;
    private ParkingService.Summary lastSummary;

    public ParkingUI(String rawStream) {
        this.rawStream = rawStream;
    }

    public void start() {
        try {
            runMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nВвод завершён.");
        }
    }

    private void runMenu() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = input.readInt("Выбор: ");
            switch (choice) {
                case 0 -> running = false;
                case 1 -> loadStream();
                case 2 -> processStream();
                case 3 -> printHistory();
                case 4 -> printBrands();
                case 5 -> printRegistry();
                case 6 -> printStatus();
                default -> System.out.println("Такого пункта нет.");
            }
        }
    }

    private void showMenu() {
        System.out.println("\n=== ГОРОДСКАЯ ПАРКОВКА (SmartParkingPackage) ===");
        System.out.println("1. Загрузить поток записей (демо-данные)");
        System.out.println("2. Обработать поток");
        System.out.println("3. Полная история въездов и выездов");
        System.out.println("4. Уникальные марки машин (ENTRY), по алфавиту");
        System.out.println("5. Справочник автовладельцев");
        System.out.println("6. Состояние парковки");
        System.out.println("0. Выход");
    }

    private void loadStream() {
        loadedStream = rawStream;
        lastSummary = null;
        System.out.println("Загружен поток: " + loadedStream.split("//", -1).length + " порций.");
    }

    private void processStream() {
        if (loadedStream == null) {
            System.out.println("Сначала загрузите поток (пункт 1).");
            return;
        }
        var result = service.processStream(loadedStream);
        System.out.println(result.message());
        if (!result.success()) {
            return;
        }
        lastSummary = result.value();
        System.out.println("Принято: " + lastSummary.accepted()
                + ", отбраковано: " + lastSummary.rejected());
        for (String reason : lastSummary.rejectedDetails()) {
            System.out.println("  - " + reason);
        }
    }

    private void printHistory() {
        List<ParkingRecord> history = service.history();
        if (history.isEmpty()) {
            System.out.println("История пуста: сначала обработайте поток (пункт 2).");
            return;
        }
        System.out.println("\n=== ПОЛНАЯ ИСТОРИЯ ===");
        for (ParkingRecord record : history) {
            String brand = registry.brandOf(record.permitId());
            System.out.println(record.time() + " | " + record.action()
                    + " | " + record.permitId().code() + " | " + brand);
        }
        System.out.println("Всего записей: " + history.size());
    }

    private void printBrands() {
        List<String> brands = statistics.uniqueEntryBrands(service.history(), registry);
        System.out.println("\n=== УНИКАЛЬНЫЕ МАРКИ (ENTRY) ===");
        if (brands.isEmpty()) {
            System.out.println("Список пуст.");
            return;
        }
        int i = 1;
        for (String brand : brands) {
            System.out.println(i++ + ". " + brand);
        }
    }

    private void printRegistry() {
        Map<PermitId, CarOwner> owners = registry.snapshot();
        System.out.println("\n=== СПРАВОЧНИК АВТОВЛАДЕЛЬЦЕВ ===");
        for (CarOwner owner : owners.values()) {
            System.out.println(owner.permitId().code() + " -> " + owner.brand());
        }
        System.out.println("Всего записей: " + owners.size());
    }

    private void printStatus() {
        if (lastSummary == null) {
            System.out.println("Поток ещё не обработан (пункт 2).");
            return;
        }
        System.out.println("\n=== СОСТОЯНИЕ ===");
        System.out.println("Записей в истории: " + service.history().size());
        for (PermitId id : registry.snapshot().keySet()) {
            System.out.println(id.code() + ": " + (service.isInside(id) ? "внутри" : "не на парковке"));
        }
    }
}
