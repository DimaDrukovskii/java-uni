package parking.storage;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import parking.model.CarOwner;
import parking.model.PermitId;

/**
 * Справочник автовладельцев: {@code ID пропуска -> марка машины}.
 *
 * <p>Это и есть «база данных» из задания, реализованная через {@link Map}.
 * Ключ — {@link PermitId}, поэтому невалидный пропуск в справочник
 * физически не попадёт.
 *
 * <p>Контракт: {@code docs/parking/files/08-OwnerRegistry.md}
 */
public class OwnerRegistry {

    private final Map<PermitId, CarOwner> owners = new LinkedHashMap<>();

    /** Справочник с демонстрационными данными из задания. */
    public static OwnerRegistry demo() {
        OwnerRegistry registry = new OwnerRegistry();
        registry.register(new CarOwner(new PermitId("PARK-701"), "Kia Rio"));
        registry.register(new CarOwner(new PermitId("PARK-702"), "Lada Vesta"));
        registry.register(new CarOwner(new PermitId("PARK-703"), "Toyota Corolla"));
        registry.register(new CarOwner(new PermitId("PARK-704"), "Renault Logan"));
        return registry;
    }

    /** Добавляет или заменяет запись справочника. */
    public void register(CarOwner owner) {
        Objects.requireNonNull(owner, "owner не может быть null");
        owners.put(owner.permitId(), owner);
    }

    /** Есть ли такой пропуск в справочнике. */
    public boolean contains(PermitId permitId) {
        return owners.containsKey(permitId);
    }

    /**
     * Марка машины по пропуску.
     *
     * @return марка либо {@code null}, если пропуска в справочнике нет
     */
    public String brandOf(PermitId permitId) {
        CarOwner owner = owners.get(permitId);
        return owner == null ? null : owner.brand();
    }

    /** Количество записей в справочнике. */
    public int size() {
        return owners.size();
    }

    /** Копия справочника только для чтения — для вывода в интерфейсе. */
    public Map<PermitId, CarOwner> snapshot() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(owners));
    }
}
