# 08. `OwnerRegistry`

**Слой:** `storage` · **Файл:** `src/parking/storage/OwnerRegistry.java` · **TODO:** нет

## Назначение

«База данных» из задания: справочник автовладельцев на `Map`.

```java
Map<PermitId, CarOwner> owners = new LinkedHashMap<>();
```

## Почему `Map`, а не `List`

- поиск марки по пропуску за O(1) вместо перебора;
- ключ уникален по определению — дубликат пропуска в справочнике невозможен;
- `Map<PermitId, …>` вместо `Map<String, …>` — компилятор не даст положить
  туда мусорный пропуск, потому что `PermitId` уже валиден.

## Почему `LinkedHashMap`

Порядок вставки сохраняется, и справочник в меню печатается в том же порядке,
в котором его заполнили. `HashMap` перемешал бы строки при каждом запуске —
на защите это выглядит как нестабильность.

## Контракт

| Метод | Что делает |
|---|---|
| `demo()` | справочник из 4 записей задания |
| `register(CarOwner)` | добавить/заменить запись |
| `contains(PermitId)` | есть ли пропуск |
| `brandOf(PermitId)` | марка или `null` |
| `size()` | сколько записей |
| `snapshot()` | копия только для чтения — для печати |

## Почему `brandOf` возвращает `null`, а не бросает исключение

Отсутствие пропуска — нормальная ситуация (в потоке есть `PARK-999`).
Вызывающий код обязан это обработать, и `null` здесь — самый явный сигнал.
В `StatisticsService` такие записи просто пропускаются.

## Проверка

```java
OwnerRegistry.demo().size()                                  // 4
OwnerRegistry.demo().brandOf(new PermitId("PARK-701"))       // "Kia Rio"
OwnerRegistry.demo().contains(new PermitId("PARK-999"))      // false
OwnerRegistry.demo().brandOf(new PermitId("PARK-999"))       // null
```
