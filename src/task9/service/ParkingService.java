package task9.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import task9.model.OperationResult;
import task9.model.PermitId;
import task9.model.ParkingRecord;
import task9.parse.RecordParser;
import task9.storage.OwnerRegistry;
import task9.storage.ParkingHistory;
import task9.validate.PermitValidator;

/**
 * Ядро предметной области: принимает поток записей и решает судьбу каждой.
 *
 * <p>Здесь живут бизнес-правила, которых нет в задании явно, но без которых
 * слово «успешно» в статистике ничего не значит:
 * <ul>
 *   <li>пропуск должен быть в справочнике;</li>
 *   <li>нельзя въехать дважды без выезда;</li>
 *   <li>нельзя выехать, не въехав.</li>
 * </ul>
 * Правила и обоснование: {@code docs/task9/00-overview.md}.
 *
 * <p>Контракт: {@code docs/task9/files/10-ParkingService.md}
 */
public class ParkingService {

    /** Итог обработки потока: сколько приняли, сколько отбраковали и почему. */
    public record Summary(int accepted, int rejected, List<String> rejectedDetails) {
        public Summary {
            rejectedDetails = List.copyOf(rejectedDetails);
        }
    }

    private final RecordParser parser;
    private final OwnerRegistry registry;
    private final ParkingHistory history = new ParkingHistory();
    private final Set<PermitId> inside = new HashSet<>();

    public ParkingService(OwnerRegistry registry) {
        this.registry = registry;
        this.parser = new RecordParser(new PermitValidator());
    }

    /**
     * Обрабатывает весь поток записей.
     *
     * <p>Каждый вызов начинает заново: история и состояние «внутри»
     * очищаются, поэтому повторный прогон не удваивает данные.
     */
    public OperationResult<Summary> processStream(String rawStream) {
        // TODO: реализовать по docs/task9/files/10-ParkingService.md
        throw new UnsupportedOperationException("TODO: ParkingService.processStream");
    }

    /** Полная история принятых записей. */
    public List<ParkingRecord> history() {
        return history.all();
    }

    /** Находится ли машина внутри прямо сейчас. */
    public boolean isInside(PermitId permitId) {
        return inside.contains(permitId);
    }

    /** Очищает историю и состояние «внутри» (используется перед новым прогоном). */
    public void reset() {
        history.clear();
        inside.clear();
    }

    private void addRejected(List<String> details, String reason) {
        details.add(reason);
    }
}
