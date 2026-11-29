package task7;

/** Неизменяемый результат доменной операции. */
public record OperationResult<T>(boolean success, String message, T value) {
    public OperationResult(boolean success, String message) {
        this(success, message, null);
    }

    public static <T> OperationResult<T> failure(String message) {
        return new OperationResult<>(false, message, null);
    }

    public static <T> OperationResult<T> success(String message, T value) {
        return new OperationResult<>(true, message, value);
    }

    public static OperationResult<Void> success(String message) {
        return new OperationResult<>(true, message, null);
    }
}
