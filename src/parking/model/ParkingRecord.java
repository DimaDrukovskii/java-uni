package parking.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Один факт истории: кто, когда и что сделал у шлагбаума.
 *
 * <p>Марки машины здесь нет: это справочные данные, за ними идут в
 * {@code parking.storage.OwnerRegistry}. Так история остаётся списком
 * фактов, а не копией справочника.
 *
 * <p>Контракт: {@code docs/parking/files/04-ParkingRecord.md}
 */
public record ParkingRecord(PermitId permitId, LocalTime time, Action action) {

    public ParkingRecord {
        Objects.requireNonNull(permitId, "permitId не может быть null");
        Objects.requireNonNull(time, "time не может быть null");
        Objects.requireNonNull(action, "action не может быть null");
    }
}
