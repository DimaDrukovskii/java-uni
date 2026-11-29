package parking.model;

/**
 * Единый результат операции доменного слоя.
 *
 * <p>Ошибки пользовательского ввода возвращаются как {@code failure(...)},
 * а не бросаются исключением. Исключения остаются только для ошибок
 * программиста (например, неверный формат в {@link PermitId}).
 *
 * <p>Контракт: {@code docs/parking/files/05-OperationResult.md}
 */
public record OperationResult<T>(boolean success, String message, T value) {

    public static <T> OperationResult<T> failure(String message) {
        return new OperationResult<>(false, message, null);
    }

    public static <T> OperationResult<T> success(String message, T value) {
        return new OperationResult<>(true, message, value);
    }

    public static OperationResult<Void> ok(String message) {
        return new OperationResult<>(true, message, null);
    }

    /** Удобно в тестах: получить значение или упасть с причиной. */
    public T orElseThrow() {
        if (!success) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
