package parking.service;

import java.util.List;

import parking.model.ParkingRecord;
import parking.storage.OwnerRegistry;

/**
 * Статистика по уже принятой истории.
 *
 * <p>Считает только то, что просит задание: уникальные марки машин,
 * успешно совершивших ENTRY, без дубликатов и по алфавиту.
 *
 * <p>Контракт: {@code docs/parking/files/11-StatisticsService.md}
 */
public class StatisticsService {

    /**
     * Уникальные марки машин, которые успешно въехали.
     *
     * <p>Записи EXIT не учитываются. Если пропуска нет в справочнике,
     * марку взять неоткуда — такая запись пропускается.
     *
     * @return марки без дубликатов, отсортированные по алфавиту
     */
    public List<String> uniqueEntryBrands(List<ParkingRecord> history, OwnerRegistry registry) {
        // TODO: реализовать по docs/parking/files/11-StatisticsService.md
        throw new UnsupportedOperationException("TODO: StatisticsService.uniqueEntryBrands");
    }
}
