package parking;

/**
 * Входная строка из задания: записи через {@code //}, поля через {@code |}.
 *
 * <p>Данные подобраны так, чтобы покрыть все правила сразу: мусор
 * {@code $ ! ?}, нижний регистр, неизвестный пропуск, дубликат въезда,
 * выезд без въезда, кривое время, нехватка полей и неизвестное действие.
 *
 * <p>Ожидаемый результат разбора: 20 порций, 13 принято, 7 отбраковано,
 * уникальные марки ENTRY: Kia Rio, Lada Vesta, Renault Logan, Toyota Corolla.
 *
 * <p>Контракт: {@code docs/parking/files/14-SampleStream.md}
 */
public final class SampleStream {

    private SampleStream() {
    }

    public static final String RAW_STREAM =
            " $PARK-701! | 08:15 | ENTRY // "
            + "PARK-702 | 08:20 | entry // "
            + "PARK-703? | 09:05 | ENTRY // "
            + "PARK-701 | 09:30 | EXIT // "
            + "PARK-702 | 10:00 | EXIT // "
            + "PARK-999 | 10:10 | ENTRY // "
            + "PARK-70 | 10:20 | ENTRY // "
            + "PARK-701 | 11:00 | ENTRY // "
            + "PARK-702 | 11:10 | ENTRY // "
            + "PARK-704 | 11:40 | ENTRY // "
            + "PARK-701 | 12:00 | EXIT // "
            + "PARK-702 | 12:10 | EXIT // "
            + "PARK-702 | 12:30 | ENTRY // "
            + "PARK-702 | 12:40 | ENTRY // "
            + "PARK-701 ! | 13:00 | PARK // "
            + "PARK-704 | 13:10 | EXIT // "
            + "PARK-703 | 13:20 | EXIT // "
            + "$ PARK-704 | 25:99 | ENTRY // "
            + "PARK-704 | 13:40 // "
            + "PARK-701 | 14:00 | EXIT";
}
