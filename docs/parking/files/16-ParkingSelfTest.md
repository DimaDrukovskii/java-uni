# 16. `ParkingSelfTest`

**Слой:** `test` · **Файл:** `src/parking/test/ParkingSelfTest.java` · **TODO:** да (18 тел)

## Назначение

18 проверок без JUnit — по одному требованию на проверку. Тот же приём, что
в `task6.test.TrainerTest`, только список осмысленный: каждая строка проверяет
пункт задания или решение D2–D4.

## Каркас (уже написан)

```java
private static void check(String name, boolean condition) { ... }

public static void runAll() {
    passed = 0; failed = 0;
    testCleanRemovesGarbage();
    // ... 17 остальных
    System.out.println("Итого: прошло " + passed + ", упало " + failed);
    if (failed > 0) throw new IllegalStateException("Есть упавшие проверки: " + failed);
}
```

Почему счётчики `static`: `runAll` может вызываться несколько раз, и каждый
раз счёт должен начинаться с нуля. Если забыть `passed = 0`, второй прогон
покажет удвоенные числа.

## Список проверок

| № | Метод | Что утверждает |
|---|---|---|
| 1 | `testCleanRemovesGarbage` | `" $PARK-701! "` → `PARK-701` |
| 2 | `testExtractNormalizesCase` | `" park-701 "` → `PARK-701` |
| 3 | `testExtractRejectsBadFormat` | 5 плохих входов → отказ, без исключений |
| 4 | `testActionFromText` | `entry`, ` ENTRY `, ` exit ` разбираются |
| 5 | `testActionRejectsUnknown` | `"PARK"` → отказ |
| 6 | `testParsePortion` | `PARK-701 \| 08:15 \| ENTRY` → запись |
| 7 | `testParseRejectsTwoFields` | `PARK-704 \| 13:40` → отказ |
| 8 | `testRegistryDemo` | 4 записи, `PARK-701` → `Kia Rio` |
| 9 | `testRegistryUnknownPermit` | `PARK-999` → `null` / `false` |
| 10 | `testServiceCounts` | принято 13, отбраковано 7 |
| 11 | `testServiceRejectsUnknownPermit` | `PARK-999` в причинах отказа |
| 12 | `testServiceRejectsDuplicateEntry` | `PARK-702` в 12:40 отбракован |
| 13 | `testServiceRejectsExitWithoutEntry` | `PARK-701` в 14:00 отбракован |
| 14 | `testHistoryContainsOnlyAccepted` | история ровно 13 |
| 15 | `testStatisticsBrandsSorted` | 4 марки в порядке `Kia Rio, Lada Vesta, Renault Logan, Toyota Corolla` |
| 16 | `testStatisticsHasNoDuplicates` | `Kia Rio` встречается один раз |
| 17 | `testRerunIsIdempotent` | второй прогон не меняет историю |
| 18 | `testInsideStateAfterStream` | `PARK-702` внутри, `PARK-701` и `PARK-703` нет |

## Как писать тело теста

Плохо (проверяет «не упало»):

```java
check("разбор", parser.parsePortion(...) != null);
```

Хорошо (проверяет значение):

```java
OperationResult<ParkingRecord> r = parser.parsePortion("PARK-701 | 08:15 | ENTRY");
check("разбор порции: время и действие",
        r.success() && r.value().time().equals(LocalTime.of(8, 15))
                && r.value().action() == Action.ENTRY);
```

Правило: в `check` должно быть **два-три условия**, каждое из которых ловит
свою ошибку. Одно `true` без сравнения — это не тест, а запись «оно живое».

## Проверка отрицательного случая

```java
check("PARK-70 отбракован",
        !validator.extract("PARK-70").success());
```

Для случаев с исключением (`null`, мусор) проверяй, что исключение **не**
вылетает: если вылетело, тест упадёт со стектрейсом, и это сразу видно.

## TODO

- [ ] 18 тел методов
- [ ] `java -cp out parking.Main --test` → `упало 0`
