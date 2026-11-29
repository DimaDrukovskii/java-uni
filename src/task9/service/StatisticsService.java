package task9.service;

import java.util.List;

import task9.model.ParkingRecord;
import task9.storage.OwnerRegistry;

/**
 * Статистика по уже принятой истории.
 *
 * <p>Считает только то, что просит задание: уникальные марки машин,
 * успешно совершивших ENTRY, без дубликатов и по алфавиту.
 *
 * <p>Контракт: {@code docs/task9/files/11-StatisticsService.md}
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
        // TODO: реализовать по docs/task9/files/11-StatisticsService.md
        throw new UnsupportedOperationException("TODO: StatisticsService.uniqueEntryBrands");
    }
}
