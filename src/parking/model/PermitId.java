package parking.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Идентификатор пропуска вида {@code PARK-701}.
 *
 * <p>Объект всегда валиден: если формат нарушен, это ошибка программиста,
 * поэтому здесь исключение, а не {@link OperationResult}. Проверка
 * пользовательского ввода с мусором — задача
 * {@code parking.validate.PermitValidator}.
 *
 * <p>Контракт: {@code docs/parking/files/03-PermitId.md}
 */
public record PermitId(String code) {

    /** Формат из задания: PARK- и ровно три цифры. */
    public static final Pattern FORMAT = Pattern.compile("PARK-[0-9]{3}");

    public PermitId {
        Objects.requireNonNull(code, "code не может быть null");
        if (!FORMAT.matcher(code).matches()) {
            throw new IllegalArgumentException("Нарушен формат пропуска: \"" + code + "\"");
        }
    }
}
