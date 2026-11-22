# amtek-contest-2026
Материалы к чемпионату по спортивному программированию среди школьников 8–11 классов 2026 года.

## Структура

Каждая задача — отдельный Maven-модуль. `problemA` … `problemJ` — итоговый набор. В модуле:

- `X - Название.htm` — условие задачи (кодировка windows-1251);
- `src/main/java/solver.java` — эталонное решение;
- `src/main/java/solver*.java` — альтернативные решения;
- `src/test/java/ProblemXTest.java` — проверка всех решений на тестах;
- `src/test/java/generator.java`, `validator.java`, `brute.java` — генератор тестов, проверка входных данных, переборное решение;
- `src/test/resources/NN`, `NN.a` — тесты и правильные ответы.

Общий код проверки — модуль `testUtils`.

## Сборка PDF с задачами

Нужны Python 3.10 или новее, пакет `pypdf` и актуальный Chrome, Chromium или Edge.

```powershell
py -m pip install pypdf
py booklet/build.py
```

Скрипт заново читает условия `.htm` в `problemA` … `problemJ`, встраивает схемы и пересчитывает номера страниц в оглавлении. Он обновляет `amtek-2026-problems.pdf` в корне проекта. Параметры `--output` и `--browser` задают другой путь к PDF и путь к браузеру.

Шаблон `booklet/booklet.html` содержит титульный лист и стили печати. Шаблон `booklet/problem.html` задаёт разметку одной задачи.

## Сборка архивов YANDEX для Яндекс Контеста

Нужен Python 3.10 или новее. Дополнительные пакеты не требуются.

```powershell
py -B yandex_contest/build.py                  # весь набор A–J
py -B yandex_contest/build.py --problems A E   # только задачи A и E
```

Скрипт создаёт по одному архиву `<буква>.yandex.zip` на задачу. Результаты
появятся в `target/yandex-contest/A-J/problems` или `target/yandex-contest/AE/problems`
соответственно. Параметр `--output` задаёт родительский каталог вместо
`target/yandex-contest`.

Каждый архив содержит `meta.json` с настройками, русское условие с примерами
и схемами, тесты с ответами и эталон `solutions/solver.java`.

В админке загрузите каждый архив через «Задачи → Загрузить задачу» в формате
`YANDEX`. Затем выберите импортированные задачи и добавьте их в набор.

## Запуск

Проверка всех решений на всех тестах (Java 8+, Maven 3):

```
mvn test
```

Перегенерация тестов задачи X (из каталога `problemX`, после `mvn test-compile`):

```
java -cp target/classes;target/test-classes generator
```
