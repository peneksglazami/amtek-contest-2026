# amtek-contest-2026
Материалы к чемпионату по спортивному программированию среди школьников 8–11 классов 2026 года.

## Структура

Личный тур длится 3 часа. В основном комплекте 12 задач A–L, расположенных по возрастанию сложности.
Задачи M–P оставлены в резерве. Порядок для PDF задан в [contest-plan/main.txt](contest-plan/main.txt).
Список также определяет состав архивов по умолчанию. Чтобы изменить порядок в PDF, переставьте буквы в списке.
Буквы самих задач при этом сохраняются.

Все задачи используют стандартные ввод и вывод. На тест отводится 2 секунды и 256 МБ памяти.
Для знакомства с системой подойдут A «Мандарины» и B «Снежная серия».

Каждая задача находится в отдельном Maven-модуле от `problemA` до `problemP`.

- `X - Название.htm` — условие задачи (кодировка windows-1251);
- `solution.html` — разбор задачи (фрагмент HTML в UTF-8);
- `src/main/java/solver.java` — эталонное решение;
- `src/main/python/solver.py` — решение на Python для каждой задачи основного комплекта, в том числе простые варианты для D, F, G и H;
- `src/test/java/ProblemXTest.java` — проверка всех решений на тестах;
- `src/test/java/generator.java`, `validator.java`, `brute.java` — генератор тестов, проверка входных данных, переборное решение;
- `src/test/resources/NN`, `NN.a` — тесты и правильные ответы.

Общий код проверки — модуль `testUtils`.

## Сборка PDF с условиями, разборами и тестами

Нужны Python 3.10 или новее, пакет `pypdf` и актуальный Chrome, Chromium или Edge.

```powershell
py -m pip install pypdf
py booklet/build.py
py booklet/build.py --solutions
py booklet/build.py --reserve
py booklet/build.py --reserve --solutions
py -B booklet/build.py --tests
```

Первая команда сборки читает условия `.htm`, встраивает схемы и создаёт `amtek-2026-problems.pdf`. Вторая читает разборы `solution.html` и создаёт `amtek-2026-solutions.pdf`. Флаг `--reserve` создаёт отдельные файлы `amtek-2026-problems-reserve.pdf` и `amtek-2026-solutions-reserve.pdf`. Все PDF сохраняются в корне проекта и содержат кликабельное оглавление с номерами страниц. Параметры `--output` и `--browser` задают другой путь к PDF и путь к браузеру.

Команда с `--tests` создаёт [таблицы тестов основного тура для жюри](amtek-2026-tests.pdf). Входы и ответы берутся из `src/test/resources` каждой задачи. Примеры сверяются с условиями. Для длинных входов в таблице указаны размеры данных. Если меняете тесты, проверьте комментарии в `booklet/test-notes.txt`. Строка с буквой задачи поясняет формат, а строки с буквой и номером содержат комментарии к тестам. Оформление таблиц задаёт `booklet/tests.html`.

Шаблон `booklet/booklet.html` содержит титульный лист и стили печати. Шаблон `booklet/problem.html` задаёт разметку раздела задачи в обоих PDF.

## Сборка архивов YANDEX для Яндекс Контеста

Нужен Python 3.10 или новее. Дополнительные пакеты не требуются.

```powershell
py -B yandex_contest/build.py                  # основной комплект
py -B yandex_contest/build.py --problems A E   # только задачи A и E
py -B yandex_contest/build.py --problems M N O P # резерв
```

Скрипт создаёт по одному архиву `<буква>.yandex.zip` на задачу. Результаты
появятся в `target/yandex-contest/ABCDEFGHIJKL/problems`,
`target/yandex-contest/AE/problems` и `target/yandex-contest/MNOP/problems`
соответственно. Параметр `--output` задаёт родительский каталог вместо
`target/yandex-contest`.

Каждый архив содержит `meta.json` с настройками, русское условие с примерами
и схемами, тесты с ответами и эталон `solutions/solver.java`. Короткие названия
задач для импорта (например, `dubai_chocolate`) заданы в `yandex_contest/build.py`.

В админке загрузите каждый архив через «Задачи → Загрузить задачу» в формате
`YANDEX`. Затем выберите импортированные задачи и добавьте их в набор.

## Запуск

Проверка Java-решений основного комплекта и резерва (Java 8+, Maven 3):

```
mvn test
```

Проверка решений основного комплекта на Python с выводом максимального времени на тест, включая запуск интерпретатора.
Время зависит от компьютера.

```powershell
py -B contest-plan/check_python.py
```

Перегенерация тестов задачи X (из каталога `problemX`, после `mvn test-compile`):

```
java -cp "target/classes;target/test-classes" generator
```
