# 01. `Action`

**Слой:** `model` · **Файл:** `src/parking/model/Action.java` · **TODO:** да

## Назначение

Действие у шлагбаума. Всего два значения, поэтому `enum`, а не `String`:
опечатка `"ENTRT"` не должна доживать до бизнес-логики.

## Контракт

| Метод | Вход | Выход | Ошибка |
|---|---|---|---|
| `fromText(String raw)` | поле из потока | `OperationResult<Action>` | `null`, пусто, неизвестное слово |

## Правила

1. `null` → `failure("Действие не указано.")`.
2. Обрезать пробелы по краям, привести к верхнему регистру.
3. `ENTRY` / `EXIT` → `success`.
4. Всё остальное (`PARK`, `въезд`, `""`) → `failure` с текстом, где видно,
   что пришло: `"Неизвестное действие: \"PARK\""`.

## Нельзя

- Возвращать `null` вместо результата.
- Бросать исключение на мусорный ввод (это не баг программиста).
- Использовать `switch` по `String` без нормализации регистра.

## Проверка

```java
Action.fromText("entry").value()        // ENTRY
Action.fromText(" ENTRY ").value()      // ENTRY
Action.fromText("exit").value()         // EXIT
Action.fromText("PARK")                 // success == false
Action.fromText(null)                   // success == false, без исключения
```

## TODO

- [ ] Реализовать `fromText`.
- [ ] Тесты №4–5 в `ParkingSelfTest`.
