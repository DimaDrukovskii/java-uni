# 02. `CarOwner`

**Слой:** `model` · **Файл:** `src/parking/model/CarOwner.java` · **TODO:** нет

## Назначение

Одна запись справочника: у пропуска есть владелец и марка машины.
`record` выбран потому, что это неизменяемая пара значений.

```java
public record CarOwner(PermitId permitId, String brand) { }
```

## Почему `record`, а не класс с геттерами

- `equals`/`hashCode`/`toString` уже есть — сравнение в тестах работает без кода.
- Поля `final` по умолчанию: нельзя поменять марку у существующей записи,
  нужно создавать новую.

## Что проверяет компактный конструктор

| Условие | Реакция |
|---|---|
| `permitId == null` | `NullPointerException` |
| `brand == null` | `NullPointerException` |
| `brand` из пробелов | `IllegalArgumentException` |

Это ошибки программиста, поэтому исключения — согласно решению D7.

## Проверка

```java
new CarOwner(new PermitId("PARK-701"), "Kia Rio").brand()   // "Kia Rio"
new CarOwner(null, "Kia Rio")                                // NPE
new CarOwner(new PermitId("PARK-701"), "   ")                // IllegalArgumentException
```
