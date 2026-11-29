package task8;

// Неизменяемый результат операции доменного слоя.
public record OperationResult(boolean isSuccess, String message) {
}
