# 10. `ParkingService`

**Слой:** `service` · **Файл:** `src/parking/service/ParkingService.java` · **TODO:** да

## Назначение

Мозг проекта. Здесь решается судьба каждой записи: принять или отбраковать
и почему. Это единственное место, где живут правила D2–D4.

## Контракт

| Метод | Вход | Выход |
|---|---|---|
| `processStream(String rawStream)` | весь поток | `OperationResult<Summary>` |
| `history()` | — | принятые записи по порядку |
| `isInside(PermitId)` | пропуск | находится ли машина внутри |
| `reset()` | — | очистить историю и состояние |

`Summary` — вложенный `record(accepted, rejected, rejectedDetails)`.
Список причин нужен, чтобы UI показал не только «7 отбраковано», но и **что именно**.

## Алгоритм

```
processStream(rawStream):
    если rawStream == null или пусто  → failure("Поток пуст.")
    reset()                                   // D6
    details  = []
    accepted = 0
    rejected = 0

    для каждой portion из parser.splitPortions(rawStream):
        parsed = parser.parsePortion(portion)
        если parsed неуспех:
            rejected++; details.add(parsed.message() + " | " + portion); continue

        record = parsed.value()

        если !registry.contains(record.permitId()):        // D2
            rejected++; details.add("Нет в справочнике: " + record.permitId().code()); continue

        если record.action() == ENTRY:
            если inside.contains(...):                    // D3
                rejected++; details.add("Повторный въезд: " + ...); continue
            inside.add(...)
        иначе:
            если !inside.contains(...):                   // D4
                rejected++; details.add("Выезд без въезда: " + ...); continue
            inside.remove(...)

        history.add(record)
        accepted++

    return success("Обработка завершена.", new Summary(accepted, rejected, details))
```

## Почему `reset()` в начале, а не в конце

Если `processStream` упадёт на середине, история окажется в мусорном
состоянии. Очистка в начале гарантирует: либо получился полный результат
нового прогона, либо старое состояние, но не каша.

## Сообщения об отказах

Формат один: причина + значение, чтобы по консоли было понятно, что чинить.

```
Неверный формат пропуска: "PARK-70" | PARK-70 | 10:20 | ENTRY
Нет в справочнике: PARK-999 | PARK-999 | 10:10 | ENTRY
Повторный въезд: PARK-702 | PARK-702 | 12:40 | ENTRY
Выезд без въезда: PARK-701 | PARK-701 | 14:00 | EXIT
```

## Нельзя

- Печатать в консоль (`System.out`) — это слой `ui`.
- Читать `Scanner` — поток приходит параметром.
- Кидать исключение на кривую запись — это отказ, а не авария.
- Проверять формат пропуска вручную — за это отвечает `PermitValidator`.
- Дублировать проверку `parsePortion`: если парсер уже вернул отказ,
  второй раз то же самое проверять не нужно.

## Проверка

```java
ParkingService service = new ParkingService(OwnerRegistry.demo());
Summary s = service.processStream(SampleStream.RAW_STREAM).value();
s.accepted()            // 13
s.rejected()            // 7
service.history().size()// 13
service.isInside(new PermitId("PARK-702"))   // true
service.isInside(new PermitId("PARK-701"))   // false
```

## TODO

- [ ] `processStream`
- [ ] тесты №10–14, 17–18
