package task9.parse;

import java.util.List;

import task9.model.OperationResult;
import task9.model.ParkingRecord;
import task9.validate.PermitValidator;

/**
 * Превращает сырой текст потока в записи {@link ParkingRecord}.
 *
 * <p>Отвечает только за разбор: делит поток на порции по {@code //},
 * порцию — на три поля по {@code |}, разбирает время и действие.
 * Проверку пропуска делегирует {@link PermitValidator}.
 *
 * <p>Контракт: {@code docs/task9/files/07-RecordParser.md}
 */
public class RecordParser {

    private final PermitValidator validator;

    public RecordParser(PermitValidator validator) {
        this.validator = validator;
    }

    /**
     * Делит поток на порции по разделителю {@code //}.
     *
     * <p>Пустые порции сохраняются: их отбраковка — забота
     * {@code ParkingService}, чтобы статистика отбраковки была честной.
     */
    public List<String> splitPortions(String rawStream) {
        // TODO: реализовать по docs/task9/files/07-RecordParser.md
        throw new UnsupportedOperationException("TODO: RecordParser.splitPortions");
    }

    /**
     * Разбирает одну порцию вида {@code ID | Время | Действие}.
     *
     * <p>Ошибки: не три поля, пустое поле, кривой пропуск, кривое время,
     * неизвестное действие.
     */
    public OperationResult<ParkingRecord> parsePortion(String portion) {
        // TODO: реализовать по docs/task9/files/07-RecordParser.md
        throw new UnsupportedOperationException("TODO: RecordParser.parsePortion");
    }
}
