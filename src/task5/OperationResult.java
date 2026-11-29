package task5;

public class OperationResult {
    private boolean success;
    private String message;
    private Projector projector;

    public OperationResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public OperationResult(boolean success, String message, Projector projector) {
        this.success = success;
        this.message = message;
        this.projector = projector;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Projector getProjector() {
        return projector;
    }
}