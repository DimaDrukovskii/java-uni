package task6.model;

public class OperationResult {
    public enum Status {
        OK,
        TIME_NOT_POSITIVE,
        PEDALS_STOPPED,
        LOAD_MISSING,
        PART_MISSING,
        WHEEL_COUNT_INVALID,
        WHEEL_DIAMETER_INVALID,
        PARTS_INCOMPATIBLE
    }

    private final Status status;

    public OperationResult(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public boolean isSuccess() {
        return status == Status.OK;
    }
}