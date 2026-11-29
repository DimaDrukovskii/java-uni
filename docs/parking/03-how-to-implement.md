# 03. Как это писать: порядок работы

Общий принцип: **не пиши файл целиком сразу**. Сначала прочитай спеку,
потом реализуй один метод, потом проверь, потом следующий.

## Шаг 0. Подготовка (5 минут)

```bash
cd "Java uni"
javac -d out $(find src -name "*.java")   # должно собраться без ошибок
java -cp out parking.Main --test          # сейчас упадёт на первом TODO — это норма
```

Убедись, что проект собирается **до** твоих изменений: тогда любая поломка —
это твоя правка, а не исходное состояние.

## Шаг 1. `Action.fromText` (10 минут)

**Файл:** [`src/parking/model/Action.java`](../src/parking/model/Action.java) ·
**спека:** [`files/01-Action.md`](files/01-Action.md)

Что нужно: обрезать пробелы, привести к верхнему регистру, сравнить с именами
констант, иначе вернуть отказ.

Проверка — временный `main` в этом же классе или запуск теста №4–5.

## Шаг 2. `PermitValidator` (20 минут)

**Файл:** [`src/parking/validate/PermitValidator.java`](../src/parking/validate/PermitValidator.java) ·
**спека:** [`files/06-PermitValidator.md`](files/06-PermitValidator.md)

Два метода:

- `clean` — убрать `$ ! ?` и все пробелы;
- `extract` — `clean` → верхний регистр → `PermitId.FORMAT` → `new PermitId(...)`
  либо `OperationResult.failure(...)`.

**Важно:** `null` и пустая строка — это отказ, а не исключение.
`new PermitId("PARK-70")` бросит исключение — его надо **не допустить**,
проверив регуляркой заранее.

Проверка: тесты №1–3.

## Шаг 3. `RecordParser` (30 минут)

**Файл:** [`src/parking/parse/RecordParser.java`](../src/parking/parse/RecordParser.java) ·
**спека:** [`files/07-RecordParser.md`](files/07-RecordParser.md)

- `splitPortions`: `rawStream.split("//", -1)` — именно `-1`, иначе Java
  выбросит пустые порции в конце и статистика отбраковки станет нечестной.
- `parsePortion`: `split("\\|", -1)` → три поля → каждое поле проверяется
  своим методом → собрать `new ParkingRecord(...)`.
- Время: `DateTimeFormatter.ofPattern("H:mm")`; ловить `DateTimeParseException`.

Проверка: тесты №6–7.

## Шаг 4. `ParkingService.processStream` (40 минут) — главный шаг

**Файл:** [`src/parking/service/ParkingService.java`](../src/parking/service/ParkingService.java) ·
**спека:** [`files/10-ParkingService.md`](files/10-ParkingService.md)

Скелет:

```java
reset();                                  // D6
List<String> details = new ArrayList<>();
int accepted = 0;
int rejected = 0;

for (String portion : parser.splitPortions(rawStream)) {
    var parsed = parser.parsePortion(portion);
    if (!parsed.success()) { rejected++; details.add("<причина>: " + portion); continue; }

    ParkingRecord record = parsed.value();

    if (!registry.contains(record.permitId())) { rejected++; ... continue; }   // D2

    if (record.action() == Action.ENTRY) {
        if (inside.contains(...)) { rejected++; ... continue; }               // D3
        inside.add(...);
    } else {
        if (!inside.contains(...)) { rejected++; ... continue; }              // D4
        inside.remove(...);
    }
    history.add(record);
    accepted++;
}
return OperationResult.success("Обработка завершена.", new Summary(accepted, rejected, details));
```

Проверка: **принято 13, отбраковано 7** на демо-данных (тесты №10–13).

Если получилось 12 или 14 — не правь цифру в тесте. Найди, какая именно
запись прошла или не прошла, и сверь с таблицей в [`00-overview.md`](00-overview.md#5-ожидаемый-результат-на-samplestream).

## Шаг 5. `StatisticsService.uniqueEntryBrands` (20 минут)

**Файл:** [`src/parking/service/StatisticsService.java`](../src/parking/service/StatisticsService.java) ·
**спека:** [`files/11-StatisticsService.md`](files/11-StatisticsService.md)

Два равноправных решения:

```java
// вариант 1 — через коллекцию
Set<String> brands = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
// вариант 2 — через stream
history.stream().filter(...).map(...).filter(Objects::nonNull).distinct().sorted(...).toList();
```

Проверка: тесты №15–16, ровно 4 марки в порядке `Kia Rio, Lada Vesta, Renault Logan, Toyota Corolla`.

## Шаг 6. `ParkingSelfTest` (30 минут)

**Файл:** [`src/parking/test/ParkingSelfTest.java`](../src/parking/test/ParkingSelfTest.java) ·
**спека:** [`files/16-ParkingSelfTest.md`](files/16-ParkingSelfTest.md)

Тела тестов — это и есть твоя проверка. Пиши их **после** своей реализации:
сначала код, потом проверка, а не наоборот.

Хороший тест отвечает на вопрос «что сломается, если я ошибусь», а не
«как выглядит счастливый случай».

## Шаг 7. Прогон и коммит

```bash
javac -d out $(find src -name "*.java")
java -cp out parking.Main --test     # ожидаем: упало 0
java -cp out parking.Main            # меню: 1 → 2 → 3 → 4
git add src/parking docs/parking
git commit -m "parking: реализован разбор потока и статистика"
```

## Как искать ошибку

| Что видишь | Что это значит |
|---|---|
| `UnsupportedOperationException: TODO: ...` | этот метод ещё не написан |
| `NullPointerException` в `parsePortion` | `split` вернул не 3 поля, не проверен `length` |
| `DateTimeParseException` | не поймано исключение при разборе времени |
| `IllegalArgumentException: Нарушен формат пропуска` | вызываешь `new PermitId(...)` без проверки регулярией |
| принято 13, но история 12 | `history.add` стоит не в той ветке |
| марки не сортируются | `TreeSet` без компаратора или `sorted()` без `CASE_INSENSITIVE_ORDER` |

## Что говорить про ИИ

Честный вариант сильнее выкрутасов:

> «Архитектуру и документацию я разбирал с помощником, код писал по ним.
> Вот как устроен поток данных, вот почему отказ — это значение, а не исключение,
> вот что я поменял, когда получилось 12 вместо 13».

К такому ответу добавь, что можешь **переписать любой метод при них** — это
проверяемо и закрывает вопрос сразу. Три вопроса, к которым стоит быть готовым,
есть в [`00-overview.md`](00-overview.md#7-что-спросят-на-защите).
