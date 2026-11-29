package parking.model;

import java.util.Objects;

/**
 * Запись справочника автовладельцев: пропуск и марка машины.
 *
 * <p>Контракт: {@code docs/parking/files/02-CarOwner.md}
 */
public record CarOwner(PermitId permitId, String brand) {

    public CarOwner {
        Objects.requireNonNull(permitId, "permitId не может быть null");
        Objects.requireNonNull(brand, "brand не может быть null");
        if (brand.isBlank()) {
            throw new IllegalArgumentException("Марка машины не может быть пустой");
        }
    }
}
