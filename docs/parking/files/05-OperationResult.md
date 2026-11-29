# 05. `OperationResult`

**Слой:** `model` · **Файл:** `src/parking/model/OperationResult.java` · **TODO:** нет

## Назначение

Единый ответ доменного слоя: получилось или нет, почему, и какое значение.
Одна форма ответа на весь проект — главное правило из разбора кода `task6`,
где одновременно были и исключения, и результаты.

```java
public record OperationResult<T>(boolean success, String message, T value) { }
```

## Контракт

| Метод | Назначение |
|---|---|
| `failure(msg)` | отказ без значения |
| `success(msg, value)` | успех со значением (`PermitId`, `Action`, `ParkingRecord`) |
| `ok(msg)` | успех без значения (`OperationResult<Void>`) |
| `orElseThrow()` | достать значение или упасть с сообщением — удобно в тестах |

## Правила

- `success == false` всегда означает `value == null`.
- Сообщение пишется по-русски, с заглавной буквы, с точкой — оно идёт
  прямо в консоль и в `rejectedDetails`.
- Сообщение должно быть понятно человеку, который видит поток первый раз:
  `"Пропуск PARK-999 отсутствует в справочнике."`, а не `"ERR_404"`.

## Почему не исключение

Одна кривая запись в потоке из 500 не должна ронять обработку остальных 499.
Исключение — это «останови всё», а нам нужно «отметь и иди дальше».

## Проверка

```java
OperationResult.failure("нет").success()          // false
OperationResult.failure("нет").value()            // null
OperationResult.success("ок", 42).value()         // 42
OperationResult.ok("ок").success()                // true
```
