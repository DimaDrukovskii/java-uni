# Вариант 18 — «Городская парковка» (SmartParkingPackage)

Проект-заготовка: код компилируется, но логика помечена `TODO`.
Документация описывает **что** писать и **в каком файле**, а тела методов пишешь ты.

## Как читать эти документы

1. [`00-overview.md`](00-overview.md) — задание, разбор требований, спорные решения,
   ожидаемый результат на демо-данных. **Начни отсюда.**
2. [`01-architecture.md`](01-architecture.md) — слои, правила зависимостей, поток данных.
3. [`02-file-map.md`](02-file-map.md) — карта: файл → ответственность → что внутри.
4. [`03-how-to-implement.md`](03-how-to-implement.md) — порядок работы по шагам,
   команды проверки, что спросят на защите.
5. [`files/`](files/) — по одной спеке на каждый Java-файл: контракт методов,
   правила, запреты, критерий готовности.

## Правило работы

> Один шаг = одна спека = один коммит. Не переходи к следующему файлу, пока
> текущий не компилируется и не проходит свою проверку.

## Где что лежит

```
src/parking/
├── Main.java                 точка входа (меню или --test)
├── SampleStream.java         входная строка из задания
├── model/                    данные: Action, PermitId, CarOwner, ParkingRecord, OperationResult
├── validate/PermitValidator  чистка мусора + проверка PARK-[0-9]{3}
├── parse/RecordParser        "//" и "|" → ParkingRecord
├── storage/                  OwnerRegistry (Map) и ParkingHistory (List)
├── service/                  ParkingService (правила) и StatisticsService (статистика)
├── ui/                       ConsoleInput и ParkingUI (System.out только здесь)
└── test/ParkingSelfTest      18 самопроверок
```

## Быстрый старт

```bash
javac -d out $(find src -name "*.java")
java -cp out parking.Main          # меню
java -cp out parking.Main --test   # только самопроверки
```

Сейчас любой пункт меню, доходящий до `TODO`, падает с
`UnsupportedOperationException` — это нормально для заготовки.
