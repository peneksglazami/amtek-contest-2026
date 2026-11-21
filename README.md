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

## Запуск

Проверка всех решений на всех тестах (Java 8+, Maven 3):

```
mvn test
```

Перегенерация тестов задачи X (из каталога `problemX`, после `mvn test-compile`):

```
java -cp target/classes;target/test-classes generator
```
