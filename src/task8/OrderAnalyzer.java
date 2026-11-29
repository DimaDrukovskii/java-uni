package task8;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Доменный слой: здесь нет ввода с клавиатуры и печати в консоль.
public class OrderAnalyzer {
    private static final int IGNORE_CASE = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    // Номер: ЗАКАЗ-, четыре цифры, дефис, три цифры.
    private static final Pattern ORDER_ID = Pattern.compile("[#+_\\s]*(ЗАКАЗ-[0-9]{4}-[0-9]{3})[#+_\\s]*", IGNORE_CASE);
    // Цена в рублях. Группа (1) содержит только число.
    private static final Pattern PRICE = Pattern.compile(
            "[#+_\\s]*ЦЕНА[#+_\\s]*:[#+_\\s]*([0-9]+)[#+_\\s]+РУБ\\.[#+_\\s]*", IGNORE_CASE);
    // Находим только слова имени, остальные символы пропускаем.
    private static final Pattern WORD = Pattern.compile("[\\p{L}]+");

    private Order[] orders;
    private int acceptedCount;
    private int rejectedCount;

    public OperationResult initialize() {
        orders = null;
        acceptedCount = 0;
        rejectedCount = 0;
        return new OperationResult(true, "Система инициализирована. Данные загружены.");
    }

    public OperationResult processStream(String rawStream) {
        if (rawStream == null || rawStream.isBlank()) {
            return new OperationResult(false, "Сначала загрузите данные: пункт 1.");
        }
        String[] portions = rawStream.split("//", -1);
        orders = new Order[portions.length];
        acceptedCount = 0;
        rejectedCount = 0;
        for (String portion : portions) {
            processPortion(portion);
        }
        return new OperationResult(true, "Успешно обработано: " + acceptedCount
                + ", Отбраковано: " + rejectedCount);
    }

    private void processPortion(String portion) {
        String[] fields = portion.split(";", -1);
        if (fields.length != 3) {
            rejectedCount++;
            return;
        }

        String id = fields[0].strip();
        if (!validateOrderId(id)) {
            rejectedCount++;
            return;
        }
        String price = extractPrice(fields[1]);
        if (price == null) {
            rejectedCount++;
            return;
        }
        String name = cleanCustomerName(fields[2]);
        if (name.isEmpty()) {
            rejectedCount++;
            return;
        }

        // Сохраняем только полностью проверенный заказ.
        orders[acceptedCount] = new Order(ORDER_ID.matcher(id).replaceAll("$1").toUpperCase(Locale.ROOT), price, name);
        acceptedCount++;
    }

    public boolean validateOrderId(String id) {
        if (id == null) {
            return false;
        }
        return ORDER_ID.matcher(id.strip()).matches();
    }

    public String extractPrice(String rawLine) {
        if (rawLine == null) {
            return null;
        }
        Matcher matcher = PRICE.matcher(rawLine);
        if (!matcher.matches()) {
            return null;
        }
        return matcher.group(1);
    }

    public String cleanCustomerName(String rawName) {
        if (rawName == null) {
            return "";
        }
        Matcher words = WORD.matcher(rawName);
        StringBuilder name = new StringBuilder();
        while (words.find()) {
            String word = words.group().toLowerCase(Locale.ROOT);
            if (name.length() > 0) {
                name.append(' ');
            }
            name.append(word.substring(0, 1).toUpperCase(Locale.ROOT));
            name.append(word.substring(1));
        }
        return name.toString();
    }

    public OperationResult buildReport() {
        if (orders == null) {
            return new OperationResult(false, "Сначала обработайте поток: пункт 2.");
        }
        StringBuilder report = new StringBuilder();
        report.append("\n=== ОТЧЕТ ПО ИНТЕРНЕТ-ЗАКАЗАМ ===\n");
        // Общая часть задания требует фильтрацию: пропускаем первую валидную запись.
        report.append("Фильтр отчета: первая валидная запись пропущена.\n");
        for (int i = 1; i < acceptedCount; i++) {
            Order order = orders[i];
            report.append(order.id())
                    .append(" | ").append(order.price()).append(" РУБ.")
                    .append(" | ").append(order.customerName()).append('\n');
        }
        report.append("Успешно обработано: ").append(acceptedCount)
                .append(", Отбраковано: ").append(rejectedCount).append('\n');
        return new OperationResult(true, report.toString());
    }
}
