# 05. Как связаны файлы в `task9`

Документ для защиты: кто кого знает, кто кого создаёт, что происходит
при нажатии каждого пункта меню и что сломается, если убрать файл.

Все стрелки ниже проверены по фактическим `import` в коде, а не по памяти.

---

## 1. Граф зависимостей

Стрелка `A ──► B` читается «`A` импортирует `B`», то есть «`A` знает про `B`».

```
                        ┌──────────────┐
                        │    Main      │
                        └───┬──────┬───┘
                            │      │
              ┌─────────────▼──┐  ┌▼─────────────────────┐
              │  ParkingUI     │  │  ParkingSelfTest     │
              └───┬────────┬───┘  └───┬──────────────────┘
                  │        │          │  (импортирует всё:
                  │        │          │   это его работа)
      ┌───────────▼──┐  ┌──▼────────┐ │
      │StatisticsSvc │  │ParkingSvc │◄┘
      └───────┬──────┘  └──┬──┬──┬──┘
              │            │  │  └──────────────┐
              │            │  │                 │
     ┌────────▼───────┐ ┌──▼──▼───────┐  ┌──────▼────────┐
     │ OwnerRegistry  │ │RecordParser │  │ParkingHistory │
     └────────┬───────┘ └──────┬──────┘  └──────┬────────┘
              │                │                │
              │         ┌──────▼────────┐       │
              │         │PermitValidator│       │
              │         └──────┬────────┘       │
              └────────────────┼────────────────┘
                               ▼
                      ┌─────────────────┐
                      │    model/*      │  ← никого не импортирует
                      └─────────────────┘
```

Ключевое свойство: **стрелки идут только вниз**. Ни одна нижняя папка
не импортирует верхнюю.

---

## 2. Точная таблица импортов

| Файл | Импортирует из проекта |
|---|---|
| `Main` | `ui.ParkingUI`, `test.ParkingSelfTest` |
| `SampleStream` | — |
| `model.Action` | — (только `OperationResult` из своего пакета) |
| `model.PermitId` | — (`java.util.regex.Pattern`) |
| `model.CarOwner` | `PermitId` |
| `model.ParkingRecord` | `PermitId`, `Action`, `java.time.LocalTime` |
| `model.OperationResult` | — |
| `validate.PermitValidator` | `model.OperationResult`, `model.PermitId` |
| `parse.RecordParser` | `validate.PermitValidator`, `model.OperationResult`, `model.ParkingRecord` |
| `storage.OwnerRegistry` | `model.CarOwner`, `model.PermitId` |
| `storage.ParkingHistory` | `model.ParkingRecord` |
| `service.ParkingService` | `parse.RecordParser`, `storage.OwnerRegistry`, `storage.ParkingHistory`, `validate.PermitValidator`, `model.OperationResult`, `model.ParkingRecord`, `model.PermitId` |
| `service.StatisticsService` | `storage.OwnerRegistry`, `model.ParkingRecord` |
| `ui.ConsoleInput` | — (`java.util.Scanner`) |
| `ui.ParkingUI` | `service.ParkingService`, `service.StatisticsService`, `storage.OwnerRegistry`, `model.CarOwner`, `model.ParkingRecord`, `model.PermitId` |
| `test.ParkingSelfTest` | `SampleStream`, `model.*`, `validate.PermitValidator`, `service.*`, `storage.OwnerRegistry` |

Что видно из таблицы — и это стоит проговорить на защите:

- `model` не импортирует **ничего** из проекта. Меняется всё остальное — модель
  не трогается.
- `ui.ParkingUI` **не** импортирует `parse` и `validate`. Меню не знает,
  как устроен разбор: оно спрашивает сервис.
- `StatisticsService` **не** импортирует `ParkingService`. Он получает историю
  параметром — поэтому его можно проверить без сервиса и без парсера.
- `ConsoleInput` вообще ничего не знает о проекте: чистый ввод.

---

## 3. Кто кого создаёт (граф объектов)

Статическая зависимость (кто импортирует) и создание объекта — разные вещи.
При запуске:

```
new ParkingUI(SampleStream.RAW_STREAM)
  ├─ registry   = OwnerRegistry.demo()
  │                 └─ 4 × new CarOwner(new PermitId("PARK-70x"), "марка")
  ├─ service    = new ParkingService(registry)
  │                 ├─ parser = new RecordParser(new PermitValidator())
  │                 └─ history = new ParkingHistory()
  └─ statistics = new StatisticsService()
```

Обрати внимание: **сервис получает справочник через конструктор**, а не создаёт
сам. Это позволяет подставить в тесте другой справочник:

```java
OwnerRegistry empty = new OwnerRegistry();
ParkingService service = new ParkingService(empty);   // все записи будут отбракованы
```

Слабые места этой цепочки (честно, для защиты):

| Место | Что не идеально | Что было бы лучше |
|---|---|---|
| `ParkingService` сам создаёт `new RecordParser(new PermitValidator())` | жёстко привязан к конкретным классам | принимать парсер параметром: `ParkingService(registry, parser)` |
| `ParkingUI` создаёт сервис и статистику сам | UI знает про создание | собрать всё в `Main` и передать готовое |

Оба пункта — не ошибки, а упрощения учебного проекта. Формулировка:
«Я знаю про внедрение зависимостей; здесь оно сделано частично, справочник
внедряется, парсер — нет, потому что он без состояния и не мешает».

---

## 4. Жизненный цикл данных

Одна и та же информация живёт в пяти видах, и на каждом шаге тип меняется:

```
1. String (сырой поток)
   "$PARK-701! | 08:15 | ENTRY // PARK-702 | 08:20 | entry // ..."
        │  RecordParser.splitPortions
        ▼
2. List<String> (20 порций)
   [" $PARK-701! | 08:15 | ENTRY ", "PARK-702 | 08:20 | entry ", ...]
        │  RecordParser.parsePortion + PermitValidator + Action.fromText
        ▼
3. ParkingRecord (одна запись)
   ParkingRecord[permitId=PARK-701, time=08:15, action=ENTRY]
        │  ParkingService: правила D2–D4
        ▼
4. List<ParkingRecord> (13 записей в ParkingHistory)
        │  StatisticsService: фильтр ENTRY + перевод в марку
        ▼
5. List<String> (4 марки, отсортированы)
   ["Kia Rio", "Lada Vesta", "Renault Logan", "Toyota Corolla"]
```

Смысл в том, что **на каждом шаге данные строже**. Строка может содержать
что угодно; `ParkingRecord` уже гарантирует валидный пропуск, валидное время
и валидное действие; `ParkingHistory` содержит только принятые записи.

Это же — ответ на вопрос «зачем столько классов». Каждый тип фиксирует
инвариант, и дальше по потоку можно не перепроверять данные.

---

## 5. Сценарий «Обработать поток» (пункт 2 меню)

Самая длинная цепочка вызовов, её спрашивают чаще всего.

```
ParkingUI.processStream()
 │  проверка: loadedStream != null
 ├─► ParkingService.processStream(loadedStream)
 │     │
 │     ├─► reset()                            history.clear(); inside.clear()
 │     │
 │     ├─► parser.splitPortions(raw)          ──► List<String>, 20 штук
 │     │
 │     └─► for (String portion : ...)
 │           │
 │           ├─► parser.parsePortion(portion)
 │           │     ├─► validator.extract(field[0])
 │           │     │     ├─► clean()          убирает $ ! ? и пробелы
 │           │     │     ├─► toUpperCase(Locale.ROOT)
 │           │     │     ├─► PermitId.FORMAT.matcher(...).matches()
 │           │     │     └─► new PermitId(cleaned)   или failure
 │           │     ├─► parseTime(field[1])    LocalTime.parse("H:mm")
 │           │     ├─► Action.fromText(field[2])
 │           │     └─► new ParkingRecord(permitId, time, action)
 │           │
 │           ├─► registry.contains(permitId)   ── D2, иначе отказ
 │           ├─► inside.contains / add / remove ── D3 для ENTRY, D4 для EXIT
 │           ├─► history.add(record)
 │           └─► accepted++         (или rejected++ + причина в details)
 │
 ├─► result.value() → Summary(accepted, rejected, details)
 │
 └─► печать: 20 порций, 13 принято, 7 отбраковано, список причин
```

Кто в этой цепочке **чего не делает**:

| Файл | Не делает | Делает кто-то другой |
|---|---|---|
| `ParkingUI` | не решает, можно ли въехать | `ParkingService` |
| `ParkingService` | не разбирает текст | `RecordParser` |
| `RecordParser` | не решает, есть ли пропуск в справочнике | `ParkingService` |
| `PermitValidator` | не знает про поток и историю | `RecordParser` |
| `ParkingHistory` | не решает, что записывать | `ParkingService` |

---

## 6. Сценарий «История» (пункт 3) и «Марки» (пункт 4)

Короткие цепочки, зато видно, что статистика не лезет в сервис:

```
Пункт 3:
ParkingUI.printHistory()
 ├─► service.history()            ──► ParkingHistory.all() ──► List.copyOf
 ├─► для каждой записи: registry.brandOf(record.permitId())   марка или null
 └─► печать: время | действие | пропуск | марка

Пункт 4:
ParkingUI.printBrands()
 ├─► service.history()                                  только чтение истории
 ├─► statistics.uniqueEntryBrands(history, registry)
 │     ├─ фильтр action == ENTRY
 │     ├─ brandOf(...) → null отбрасывается
 │     ├─ TreeSet(CASE_INSENSITIVE_ORDER)   уникальность + сортировка
 │     └─ List.copyOf
 └─► печать нумерованного списка
```

Обрати внимание: `StatisticsService` получает **и историю, и справочник
параметрами**. Он ничего не создаёт и ни к чему не привязан, кроме двух
типов — `ParkingRecord` и `OwnerRegistry`.

**На защите:** «Почему статистика не внутри `ParkingService`?» — потому что
это другая причина изменения: правила приёма меняются от бизнеса, статистика —
от требований к отчёту. Плюс так её можно посчитать по любой истории,
не перечитывая поток.

---

## 7. Что сломается, если убрать файл

| Убрать | Последствия |
|---|---|
| `model.OperationResult` | не компилируются 7 файлов: валидатор, парсер, сервисы, тест |
| `model.PermitId` | рассыпаются `CarOwner`, `ParkingRecord`, `OwnerRegistry`, `ParkingService` |
| `model.ParkingRecord` | `RecordParser`, `ParkingHistory`, оба сервиса, UI, тест |
| `model.Action` | `ParkingRecord` и весь разбор |
| `validate.PermitValidator` | не компилируются `RecordParser` и `ParkingService` |
| `parse.RecordParser` | не компилируется `ParkingService` |
| `storage.OwnerRegistry` | `ParkingService`, `StatisticsService`, `ParkingUI` |
| `storage.ParkingHistory` | `ParkingService` |
| `service.StatisticsService` | `ParkingUI` (пункт 4) |
| `ui.ConsoleInput` | `ParkingUI` |
| `SampleStream` | `Main`, `ParkingSelfTest` |

Вывод, который стоит проговорить: **`model` — фундамент**, его изменение
бьёт по всем; **`ui` — лист**, его можно заменить, ничего не сломав.

---

## 8. Восемь вопросов про связи (и короткие ответы)

1. **Почему `model` никого не импортирует?**
   Это данные предметной области. Если модель начнёт печатать или читать
   ввод, её нельзя будет переиспользовать и протестировать без консоли.

2. **Почему `PermitValidator` в отдельной папке, а не в `model`?**
   `model` — данные и инварианты; `validate` — работа с грязным вводом.
   Валидатор зависит от модели, но не наоборот.

3. **Почему `RecordParser` не ходит в `OwnerRegistry`?**
   Разбор текста и знание справочника — разные причины изменения.
   Парсер отдаёт факт, проверку наличия пропуска делает сервис.

4. **Почему `ParkingService` знает про `ParkingHistory`, а `ParkingHistory`
   не знает про `ParkingService`?**
   История — пассивное хранилище. Принимать решения — работа сервиса.
   Если бы история знала правила, её нельзя было бы использовать для отчётов
   «как есть».

5. **Почему `StatisticsService` не импортирует `ParkingService`?**
   Чтобы проверять статистику на придуманном списке записей, не поднимая
   парсер, справочник и правила.

6. **Почему UI импортирует `model`, но не `parse`?**
   Ему нужно напечатать `record.time()` и `record.action()`. А как эта запись
   получилась — не его дело.

7. **Почему `ConsoleInput` не знает о проекте вообще?**
   Ввод — техническая деталь. Так его можно переиспользовать в любом другом
   задании, и это видно по нулевому списку импортов проекта.

8. **Почему `Summary` — вложенный `record` внутри `ParkingService`?**
   Он существует только как результат `processStream` и больше нигде не нужен.
   Вложенность показывает: «это часть контракта сервиса, не самостоятельная
   сущность».

---

## 9. Одна фраза на защиту

Если попросят описать архитектуру в двух предложениях:

> «Данные идут сверху вниз: UI отдаёт строку сервису, сервис разбирает её
> парсером, парсер спрашивает валидатор, результат складывается в историю
> через справочник. Нижние слои ничего не знают о верхних, поэтому модель
> не зависит от консоли, а статистику можно посчитать по любой истории».
