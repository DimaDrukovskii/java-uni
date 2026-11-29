# 11. `StatisticsService`

**Слой:** `service` · **Файл:** `src/parking/service/StatisticsService.java` · **TODO:** да

## Назначение

Статистика по готовой истории — то, что просит задание в последнем пункте:
уникальные марки машин, успешно совершивших `ENTRY`, без дубликатов, по алфавиту.

## Контракт

| Метод | Вход | Выход |
|---|---|---|
| `uniqueEntryBrands(List<ParkingRecord>, OwnerRegistry)` | история + справочник | `List<String>` |

## Шаги

```
1. отфильтровать записи, где action == ENTRY
2. заменить PermitId на марку через registry.brandOf(...)
3. выбросить null (пропуска нет в справочнике)
4. убрать дубликаты
5. отсортировать по алфавиту
6. вернуть список
```

## Два допустимых решения

**Через коллекцию** — короче, видно структуру данных:

```java
Set<String> brands = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
for (ParkingRecord record : history) {
    if (record.action() != Action.ENTRY) continue;
    String brand = registry.brandOf(record.permitId());
    if (brand != null) brands.add(brand);
}
return List.copyOf(brands);
```

**Через stream** — компактнее, но читается тяжелее:

```java
return history.stream()
        .filter(r -> r.action() == Action.ENTRY)
        .map(r -> registry.brandOf(r.permitId()))
        .filter(Objects::nonNull)
        .distinct()
        .sorted(String.CASE_INSENSITIVE_ORDER)
        .toList();
```

Выбери один и **не смешивай** в одном методе оба стиля.

## Про сортировку

`String.CASE_INSENSITIVE_ORDER` — простой и предсказуемый вариант.
Он сравнивает по коду символа, поэтому латиница идёт раньше кириллицы:
`Kia Rio` < `Lada Vesta` < `Renault Logan` < `Toyota Corolla` — для демо-данных
это ровно алфавитный порядок.

Если в справочнике появятся русские марки («Лада», «Ауди»), понадобится
`Collator.getInstance(new Locale("ru"))` — иначе «Лада» окажется после «Toyota».
Это готовый ответ на вопрос «а если марки на русском?».

## Почему не считаем при разборе

История уже есть, статистику можно пересчитать в любой момент и по разным
правилам, не перечитывая поток. Плюс `StatisticsService` тестируется отдельно:
дал список записей — получил список марок, без парсера и справочника-заглушки.

## Почему `distinct()` не всегда достаточно

`distinct()` убирает дубликаты с учётом регистра: `"Kia Rio"` и `"kia rio"` —
разные строки. В нашем справочнике марки хранятся в одном виде, поэтому
проблемы нет. Но если бы марки приходили из потока — понадобился бы
`TreeSet` с `CASE_INSENSITIVE_ORDER`, он же убирает дубли, он же сортирует.

## Проверка

```java
List<String> brands = stats.uniqueEntryBrands(service.history(), registry);
brands.size()      // 4
brands             // [Kia Rio, Lada Vesta, Renault Logan, Toyota Corolla]
```

`Kia Rio` въезжала дважды (08:15 и 11:00) — в списке она одна. Это и есть
проверка на уникальность.

## TODO

- [ ] `uniqueEntryBrands`
- [ ] тесты №15–16
