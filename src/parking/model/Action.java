package parking.model;

/**
 * Действие над автомобилем на парковке.
 *
 * <p>Контракт: {@code docs/parking/files/01-Action.md}
 */
public enum Action {
    ENTRY,
    EXIT;

    /**
     * Разбирает действие из текста записи.
     *
     * <p>Требования: регистр не важен ({@code entry}, {@code Entry} — это ENTRY),
     * пробелы по краям не мешают, неизвестное слово — это ошибка.
     *
     * @return успех с {@code ENTRY}/{@code EXIT} либо неуспех с понятным сообщением
     */
    public static OperationResult<Action> fromText(String raw) {
        // TODO: реализовать по docs/parking/files/01-Action.md
        throw new UnsupportedOperationException("TODO: Action.fromText");
    }
}
