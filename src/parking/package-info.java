/**
 * Учебный проект «Городская парковка» (вариант 18, SmartParkingPackage).
 *
 * <p>Слои и правила зависимостей:
 * <ul>
 *   <li>{@code parking.model} — неизменяемые данные, ни от чего не зависит;</li>
 *   <li>{@code parking.validate} — чистка и проверка пропуска;</li>
 *   <li>{@code parking.parse} — разбор текста в записи;</li>
 *   <li>{@code parking.storage} — справочник владельцев и история;</li>
 *   <li>{@code parking.service} — бизнес-правила и статистика;</li>
 *   <li>{@code parking.ui} — ввод и печать, здесь же {@code System.out}.</li>
 * </ul>
 *
 * <p>Документация: {@code docs/parking/README.md}.
 */
package parking;
