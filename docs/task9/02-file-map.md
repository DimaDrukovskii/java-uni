# 02. Карта файлов

Одна строка = один Java-файл. «TODO» — значит тело метода нужно написать самому.

Подробные связи между файлами (кто кого импортирует, кто кого создаёт,
трассировка пунктов меню): [`05-file-connections.md`](05-file-connections.md).

| Файл | Слой | Ответственность | Зависит от | TODO |
|---|---|---|---|---|
| `Main.java` | — | выбор режима: меню или `--test` | `ui`, `test` | нет |
| `SampleStream.java` | — | входная строка из задания | — | нет |
| `model/Action.java` | model | `ENTRY`/`EXIT` + разбор текста | `OperationResult` | **да** |
| `model/PermitId.java` | model | валидный ID, `PARK-[0-9]{3}` | `java.util.regex` | нет |
| `model/CarOwner.java` | model | пара «пропуск + марка» | `PermitId` | нет |
| `model/ParkingRecord.java` | model | факт: кто, когда, что | `PermitId`, `LocalTime`, `Action` | нет |
| `model/OperationResult.java` | model | успех/отказ + сообщение + значение | — | нет |
| `validate/PermitValidator.java` | validate | чистка мусора, проверка формата | `model` | **да** |
| `parse/RecordParser.java` | parse | `//`, `\|`, время, действие | `model`, `validate` | **да** |
| `storage/OwnerRegistry.java` | storage | `Map<PermitId, CarOwner>` | `model` | нет |
| `storage/ParkingHistory.java` | storage | `List<ParkingRecord>` | `model` | нет |
| `service/ParkingService.java` | service | правила D2–D4, состояние «внутри» | всё ниже | **да** |
| `service/StatisticsService.java` | service | уникальные марки `ENTRY`, алфавит | `model`, `storage` | **да** |
| `ui/ConsoleInput.java` | ui | `Scanner`, защита от мусора | — | нет |
| `ui/ParkingUI.java` | ui | меню, печать | `service`, `storage` | нет |
| `test/ParkingSelfTest.java` | test | 18 самопроверок | всё | **да** |

## Порядок, в котором удобно открывать файлы

```
model (5 файлов)  →  validate  →  parse  →  storage (готово)
      →  service (2 файла)  →  test  →  ui (готово)
```

## Что где искать, когда что-то сломалось

| Симптом | Смотреть |
|---|---|
| порций не 20 | `RecordParser.splitPortions` |
| порция с мусором отбракована | `PermitValidator.clean` |
| `park-701` не принимается | `PermitValidator.extract` (D1) |
| неизвестное действие принимается | `Action.fromText` |
| `PARK-704 \| 13:40` проходит | `RecordParser.parsePortion` (проверка `fields.length`) |
| принято не 13 | `ParkingService.processStream` (правила D2–D4) |
| марок 3 или 5 | `StatisticsService.uniqueEntryBrands` |
| марки не по алфавиту | компаратор в `StatisticsService` |
| повторный прогон удваивает историю | `reset()` в начале `processStream` |
