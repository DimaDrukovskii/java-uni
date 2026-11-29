package parking.validate;

import parking.model.OperationResult;
import parking.model.PermitId;

/**
 * Чистка и проверка номера пропуска.
 *
 * <p>Здесь живёт вся грязь пользовательского ввода: мусорные символы
 * {@code $ ! ?}, лишние пробелы, нижний регистр. На выходе — либо
 * корректный {@link PermitId}, либо причина отказа.
 *
 * <p>Контракт: {@code docs/parking/files/06-PermitValidator.md}
 */
public class PermitValidator {

    /**
     * Убирает из поля текстовый мусор: символы {@code $}, {@code !}, {@code ?}
     * и любые пробельные символы по краям и внутри.
     *
     * <p>Пример: {@code " $PARK-701! "} превращается в {@code "PARK-701"}.
     */
    public String clean(String rawField) {
        // TODO: реализовать по docs/parking/files/06-PermitValidator.md
        throw new UnsupportedOperationException("TODO: PermitValidator.clean");
    }

    /**
     * Чистит поле, приводит к верхнему регистру и проверяет формат
     * {@code PARK-[0-9]{3}}.
     *
     * <p>Пустой ввод, {@code null}, лишние цифры и буквы — это неуспех,
     * а не исключение.
     */
    public OperationResult<PermitId> extract(String rawField) {
        // TODO: реализовать по docs/parking/files/06-PermitValidator.md
        throw new UnsupportedOperationException("TODO: PermitValidator.extract");
    }
}
