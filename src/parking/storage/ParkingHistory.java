package parking.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import parking.model.ParkingRecord;

/**
 * Полная история въездов и выездов — {@link List} из задания.
 *
 * <p>Класс не решает, что записывать: он только хранит факты и отдаёт их
 * копией, чтобы снаружи нельзя было испортить порядок.
 *
 * <p>Контракт: {@code docs/parking/files/09-ParkingHistory.md}
 */
public class ParkingHistory {

    private final List<ParkingRecord> records = new ArrayList<>();

    /** Добавляет запись в конец истории. */
    public void add(ParkingRecord record) {
        records.add(Objects.requireNonNull(record, "record не может быть null"));
    }

    /** Вся история по порядку; менять список снаружи нельзя. */
    public List<ParkingRecord> all() {
        return List.copyOf(records);
    }

    /** Сколько записей уже накопилось. */
    public int size() {
        return records.size();
    }

    /** Очищает историю перед обработкой нового потока. */
    public void clear() {
        records.clear();
    }
}
