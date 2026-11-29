# 03. `PermitId`

**Слой:** `model` · **Файл:** `src/parking/model/PermitId.java` · **TODO:** нет

## Назначение

Гарантия того, что в системе **не может** оказаться пропуск вида `"PARK-70"`.
Если тип `PermitId` существует, он уже валиден. Это и есть смысл value object.

## Контракт

| Элемент | Что делает |
|---|---|
| `PermitId.FORMAT` | `Pattern.compile("PARK-[0-9]{3}")` — регулярка из задания |
| `new PermitId(String)` | проверяет формат, иначе `IllegalArgumentException` |
| `code()` | само значение |

## Правила

- `null` → `NullPointerException`.
- Не совпало с `FORMAT` (в том числе `park-701`, `PARK-70`, `PARK-7011`) →
  `IllegalArgumentException`.
- Никакой «чистки» здесь нет: убрать `$ ! ?` — работа `PermitValidator`.

## Почему проверка и исключение, а не `OperationResult`

Потому что сюда попадает уже проверенное значение. Если бы `PermitId`
принимал мусор и возвращал `failure`, то `Map<PermitId, CarOwner>` мог бы
содержать ключ-мусор, и справочник перестал бы быть справочником.

Разделение: **мусор от пользователя** → `PermitValidator` (результат),
**баг в коде** → конструктор (исключение). Решение D7 в `00-overview.md`.

## Проверка

```java
new PermitId("PARK-701").code()      // "PARK-701"
new PermitId("PARK-70")              // IllegalArgumentException
new PermitId("park-701")             // IllegalArgumentException
new PermitId(null)                   // NullPointerException
```

## Подводный камень

`String.matches()` компилирует регулярку на каждом вызове. Здесь для этого
есть статическое поле `FORMAT` — используй `FORMAT.matcher(code).matches()`.
