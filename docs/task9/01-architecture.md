# 01. Архитектура и поток данных

## 1. Слои

```
┌──────────────────────────────────────────────────────────┐
│  ui/         ParkingUI, ConsoleInput                     │
│              Scanner, System.out, меню                   │
└───────────────────────────┬──────────────────────────────┘
                            │ вызывает
┌───────────────────────────▼──────────────────────────────┐
│  service/    ParkingService, StatisticsService           │
│              бизнес-правила, подсчёт статистики           │
└───────┬──────────────────┬───────────────────┬───────────┘
        │                  │                   │
┌───────▼──────┐  ┌────────▼────────┐  ┌───────▼──────────┐
│ parse/       │  │ storage/        │  │ validate/        │
│ RecordParser │  │ OwnerRegistry   │  │ PermitValidator  │
│              │  │ ParkingHistory  │  │                  │
└───────┬──────┘  └────────┬────────┘  └───────┬──────────┘
        └──────────────────┼───────────────────┘
┌──────────────────────────▼───────────────────────────────┐
│  model/   Action, PermitId, CarOwner,                    │
│           ParkingRecord, OperationResult                  │
│           чистые данные, ни от чего не зависят            │
└──────────────────────────────────────────────────────────┘
```

## 2. Правило зависимостей

Стрелка «зависит от» идёт **только вниз**. Нарушение ловится глазами по `import`.

| Слой | Может импортировать | Не может |
|---|---|---|
| `model` | `java.*` | всё остальное в проекте |
| `validate` | `model` | `parse`, `storage`, `service`, `ui` |
| `parse` | `model`, `validate` | `storage`, `service`, `ui` |
| `storage` | `model` | `parse`, `validate`, `service`, `ui` |
| `service` | `model`, `validate`, `parse`, `storage` | `ui` |
| `ui` | всё | — |

Три запрета, которые проверяют на защите:

1. **`System.out` только в `ui`.** Если модель печатает сама — её нельзя
   переиспользовать и нельзя протестировать без консоли.
2. **`Scanner` только в `ui`.** В `service` ввод с клавиатуры недопустим:
   сервис должен принимать строку параметром.
3. **`service` не знает про `ui`.** Иначе UI и правила становятся одним куском.

## 3. Поток данных

```
SampleStream.RAW_STREAM (String)
        │
        │  ParkingUI.processStream()
        ▼
ParkingService.processStream(rawStream)
        │
        ├─ parser.splitPortions(raw) ──────────► List<String> (20 порций)
        │
        └─ для каждой порции:
              parser.parsePortion(portion)
                 │
                 ├─ validator.extract(field0) ──► PermitId | отказ
                 ├─ parseTime(field1) ──────────► LocalTime | отказ
                 └─ Action.fromText(field2) ────► Action | отказ
                        │
                        ▼
                 ParkingRecord (неизменяемый)
                        │
              проверки сервиса (D2, D3, D4)
                   │                    │
                принято               отказ
                   │                    │
        history.add(record)      rejectedDetails.add(причина)
        inside.add/remove
                   │
                   ▼
        OperationResult<Summary>(accepted, rejected, details)
                   │
                   ▼
        ParkingUI печатает итог
```

Статистика считается отдельно, уже по готовой истории:

```
StatisticsService.uniqueEntryBrands(service.history(), registry)
        │
        ├─ фильтр: action == ENTRY
        ├─ перевод: PermitId -> brand через OwnerRegistry
        ├─ уникальность (TreeSet/stream.distinct)
        └─ сортировка по алфавиту
        ▼
List<String> [Kia Rio, Lada Vesta, Renault Logan, Toyota Corolla]
```

## 4. Почему слои именно такие

- **Разбор ≠ правила.** `RecordParser` не решает, можно ли въехать; он только
  переводит текст в объекты. Поэтому его можно протестировать на одной строке,
  не поднимая весь сервис.
- **Чистка ≠ разбор.** Мусор `$ ! ?` — это про формат поля пропуска,
  поэтому живёт в `validate`, а не размазан по парсеру.
- **Хранение ≠ правила.** `ParkingHistory` и `OwnerRegistry` не знают, почему
  запись отбракована; они умеют только хранить.
- **Статистика ≠ правила.** Её можно пересчитать по истории в любой момент,
  не перечитывая поток. Это и есть польза от `List` в задании.

## 5. Состояние «внутри»

`ParkingService` держит `Set<PermitId> inside` — кто сейчас на парковке.
Это состояние предметной области, а не история: из истории его можно
восстановить, но пересчитывать на каждой записи дороже.

Проверки:

- `ENTRY` + уже внутри → отказ (D3);
- `EXIT` + не внутри → отказ (D4);
- успешный `ENTRY` → `inside.add`;
- успешный `EXIT` → `inside.remove`.

Если убрать `Set`, придётся каждый раз пробегать историю заново — на 20 записях
незаметно, на 20 000 уже нет.
