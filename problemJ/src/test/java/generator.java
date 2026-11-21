import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Генератор тестов задачи "K - Коллаж". Запуск из каталога problemK.
 * <p>
 * Ответы ручных тестов посчитаны отдельно и записаны константами.
 * Случайные тесты сверяются с brute. Перед записью 1000 случайных входов
 * прогоняются в памяти и в каталог тестов не попадают.
 * <pre>
 * 01  пример 1: поворот, затем сдвиг столбцов уже по новой высоте -> eb / fc / da
 * 02  пример 2: нечётный вертикальный разрез, левая часть шире -> deabc / ijfgh
 * 03  1x1 и поворот
 * 04  1x1 и команды, которые ничего не меняют: X 0, Y 0, F, S, T
 * 05  одна строка, нечётный S
 * 06  один столбец, чётный T
 * 07  четыре R подряд возвращают исходную таблицу
 * 08  два S при чётной ширине возвращают исходную таблицу
 * 09  X 0 и X 4: сдвиг на 4 mod 3 = 1
 * 10  R, затем Y 5: модуль берётся по новой высоте 3, а не по старой 2
 * 11  отражение F
 * 12  T при нечётной высоте: верхняя часть на одну строку выше
 * 13  S при ширине 1 ничего не делает, затем столбец сдвигается
 * 14  T при высоте 1 ничего не делает, затем X 10^9
 * 15  поворот столбца 3x1 в строку
 * 16  поворот строки 1x3 в столбец
 * 17  два S при нечётной ширине не возвращают исходную строку
 * 18  F, затем R: отражение и поворот не перестановочны
 * 19  X и Y на величину, кратную стороне: таблица не меняется
 * 20-22  случайные маленькие таблицы, сверены с перебором
 * 23  200x200 и 200 команд, среди них сдвиги на 10^9 (цикл из k шагов не успевает)
 * 24  столбец 200x1: Y 10^9, разрезы и поворот, после которого сдвиг уже идёт по строке
 * 25  строка 1x200: X 10^9, отражение и вертикальный разрез
 * 26  случайная таблица 20x15 и 40 команд, сверена с перебором
 * </pre>
 */
public class generator {

    private static final long BIG = 1000000000L;

    public static void main(String[] args) throws IOException {
        stress();

        List<String> inputs = new ArrayList<String>();
        List<String> expected = new ArrayList<String>();

        add(inputs, expected, pack(new String[]{"abc", "def"}, "R", "Y 1"), "eb\nfc\nda");
        add(inputs, expected, pack(new String[]{"abcde", "fghij"}, "S"), "deabc\nijfgh");
        add(inputs, expected, pack(new String[]{"a"}, "R"), "a");
        add(inputs, expected, pack(new String[]{"z"}, "X 0", "Y 0", "F", "S", "T"), "z");
        add(inputs, expected, pack(new String[]{"abcde"}, "S"), "deabc");
        add(inputs, expected, pack(new String[]{"a", "b", "c", "d"}, "T"), "c\nd\na\nb");
        add(inputs, expected, pack(new String[]{"abc", "def"}, "R", "R", "R", "R"), "abc\ndef");
        add(inputs, expected, pack(new String[]{"abcd", "efgh"}, "S", "S"), "abcd\nefgh");
        add(inputs, expected, pack(new String[]{"abc", "def"}, "X 0", "X 4"), "bca\nefd");
        add(inputs, expected, pack(new String[]{"abc", "def"}, "R", "Y 5"), "fc\nda\neb");
        add(inputs, expected, pack(new String[]{"abc", "def"}, "F"), "cba\nfed");
        add(inputs, expected, pack(new String[]{"ab", "cd", "ef"}, "T"), "ef\nab\ncd");
        add(inputs, expected, pack(new String[]{"a", "b", "c"}, "S", "Y 1"), "b\nc\na");
        add(inputs, expected, pack(new String[]{"abcdefg"}, "T", "X " + BIG), "gabcdef");
        add(inputs, expected, pack(new String[]{"a", "b", "c"}, "R"), "cba");
        add(inputs, expected, pack(new String[]{"abc"}, "R"), "a\nb\nc");
        add(inputs, expected, pack(new String[]{"abcde"}, "S", "S"), "bcdea");
        add(inputs, expected, pack(new String[]{"ab", "cd"}, "F", "R"), "db\nca");
        add(inputs, expected, pack(new String[]{"abcd", "efgh", "ijkl"}, "X 8", "Y 9"), "abcd\nefgh\nijkl");

        Random rnd = new Random(20260321L);
        add(inputs, expected, randomCase(rnd, 4, 6, 12), null);
        add(inputs, expected, randomCase(rnd, 7, 2, 20), null);
        add(inputs, expected, randomCase(rnd, 9, 9, 25), null);
        add(inputs, expected, fullSquare(), null);
        add(inputs, expected, tallColumn(), null);
        add(inputs, expected, wideRow(), null);
        add(inputs, expected, randomCase(rnd, 20, 15, 40), null);

        if (inputs.size() < 15 || inputs.size() > 30) {
            throw new IllegalStateException("Ожидалось 15-30 тестов, получилось " + inputs.size());
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir.getAbsolutePath());
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File file : old) {
                if (file.getName().matches("[0-9]{2}(\\.a)?") && !file.delete()) {
                    throw new IOException("Не удалось удалить " + file.getAbsolutePath());
                }
            }
        }

        for (int i = 0; i < inputs.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = inputs.get(i);
            validator.validate(input);
            String answer = run(input, false);
            String bruteAnswer = run(input, true);
            if (!answer.equals(bruteAnswer)) {
                throw new IllegalStateException("Тест " + name + ": эталон и перебор разошлись");
            }
            if (expected.get(i) != null && !answer.equals(expected.get(i))) {
                throw new IllegalStateException("Тест " + name + ": эталон дал\n" + answer
                        + "\nожидалось\n" + expected.get(i));
            }
            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            System.out.println(name + " -> " + answer.split("\n", -1).length + " строк");
        }
    }

    private static void stress() {
        Random rnd = new Random(20261121L);
        for (int t = 0; t < 1000; t++) {
            int h = 1 + rnd.nextInt(12);
            int w = 1 + rnd.nextInt(12);
            int q = 1 + rnd.nextInt(30);
            String input = randomCase(rnd, h, w, q);
            validator.validate(input);
            String answer = run(input, false);
            String bruteAnswer = run(input, true);
            if (!answer.equals(bruteAnswer)) {
                throw new IllegalStateException("Стресс " + t + " разошёлся");
            }
        }
    }

    private static void add(List<String> inputs, List<String> expected, String input, String answer) {
        inputs.add(input);
        expected.add(answer);
    }

    private static String pack(String[] rows, String... commands) {
        StringBuilder text = new StringBuilder();
        text.append(rows.length).append(' ').append(rows[0].length());
        for (String row : rows) {
            text.append("\r\n").append(row);
        }
        text.append("\r\n").append(commands.length);
        for (String command : commands) {
            text.append("\r\n").append(command);
        }
        return text.toString();
    }

    private static String randomCase(Random rnd, int h, int w, int q) {
        String[] rows = new String[h];
        for (int r = 0; r < h; r++) {
            char[] row = new char[w];
            for (int c = 0; c < w; c++) {
                row[c] = (char) ('a' + rnd.nextInt(26));
            }
            rows[r] = new String(row);
        }
        String[] commands = new String[q];
        String[] kinds = {"R", "F", "S", "T", "X", "Y"};
        for (int i = 0; i < q; i++) {
            String kind = kinds[rnd.nextInt(kinds.length)];
            if (kind.equals("X") || kind.equals("Y")) {
                long k = rnd.nextInt(4) == 0 ? BIG : rnd.nextInt(40);
                commands[i] = kind + " " + k;
            } else {
                commands[i] = kind;
            }
        }
        return pack(rows, commands);
    }

    private static String fullSquare() {
        int n = 200;
        String[] rows = new String[n];
        for (int r = 0; r < n; r++) {
            char[] row = new char[n];
            for (int c = 0; c < n; c++) {
                row[c] = (char) ('a' + (r * 3 + c * 5) % 26);
            }
            rows[r] = new String(row);
        }
        String[] commands = new String[n];
        String[] kinds = {"R", "X " + BIG, "Y " + BIG, "S", "T", "F", "X 1", "Y 1"};
        for (int i = 0; i < n; i++) {
            commands[i] = kinds[i % kinds.length];
        }
        return pack(rows, commands);
    }

    private static String tallColumn() {
        int n = 200;
        String[] rows = new String[n];
        for (int r = 0; r < n; r++) {
            rows[r] = String.valueOf((char) ('a' + r % 26));
        }
        return pack(rows, "Y " + BIG, "S", "T", "R", "X " + BIG, "F", "Y 1");
    }

    private static String wideRow() {
        char[] row = new char[200];
        for (int c = 0; c < row.length; c++) {
            row[c] = (char) ('a' + c % 26);
        }
        return pack(new String[]{new String(row)}, "X " + BIG, "F", "S", "T", "R", "Y " + BIG);
    }

    private static String run(String input, boolean useBrute) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bos);
        Scanner in = new Scanner(input);
        if (useBrute) {
            brute.solve(in, out);
        } else {
            solver.solve(in, out);
        }
        out.flush();
        return new String(bos.toByteArray(), StandardCharsets.US_ASCII);
    }
}
