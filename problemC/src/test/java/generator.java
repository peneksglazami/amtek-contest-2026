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
 * Генератор тестов задачи "C - Сделай 2027". Запуск из каталога problemC.
 *
 * <pre>
 * 01 — пример 1: 20261 (2026+1), ответ 1
 * 02 — пример 2: 20270 (2027+0 и 2027-0 — разные способы), ответ 2
 * 03 — пример 3: 2010017 (ведущие нули: 017 = 17), ответ 3
 * 04 — 2027: единственный способ — вообще без знаков, ответ 1
 * 05 — минимальная длина 2: 20, ответ 0
 * 06 — 2026: способов нет, ответ 0
 * 07 — 02027: строка начинается с нуля, склейка всего в 02027 = 2027 тоже считается, ответ 2
 * 08 — 0000002027: длинная серия ведущих нулей (с унарным минусом получилось бы вдвое больше), ответ 365
 * 09 — 2000000027 (пример из плана), ответ 81
 * 10 — 2027000000: самый большой найденный ответ, 486
 * 11 — 4294969323 = 2^32 + 2027: в int склейка всех цифр превращается в 2027, ответ 0
 * 12 — 8589936619 = 2 * 2^32 + 2027: то же, ответ 0
 * 13 — 2718281828: склейка всех цифр не помещается в int, ответ 2
 * 14 — 1999912025: нужны отрицательные промежуточные суммы (1-9999+12025), ответ 17
 * 15 — 210003025: единственный способ 2-1000+3025 проходит через отрицательную сумму, ответ 1
 * 16 — 3330102023: знак перед первой цифрой запрещён (иначе 30), ответ 21
 * 17 — 1120252: знак перед первой цифрой запрещён (иначе 2), ответ 1
 * 18 — 0160002020: много нулей в середине, ответ 54
 * 19-24 — случайные строки длины 5, 6, 8, 9, 10, 10, построенные от выражения, равного 2027 (ответ не меньше 1)
 * </pre>
 */
public class generator {

    private static final String[] MANUAL = {
            "20261",
            "20270",
            "2010017",
            "2027",
            "20",
            "2026",
            "02027",
            "0000002027",
            "2000000027",
            "2027000000",
            "4294969323",
            "8589936619",
            "2718281828",
            "1999912025",
            "210003025",
            "3330102023",
            "1120252",
            "0160002020",
    };

    private static final int[] RANDOM_LENGTHS = {5, 6, 8, 9, 10, 10};

    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        for (String s : MANUAL) {
            tests.add(s);
        }
        Random r = new Random(20270101L);
        for (int len : RANDOM_LENGTHS) {
            String s = makeReachable(r, len);
            while (tests.contains(s)) {
                s = makeReachable(r, len);
            }
            tests.add(s);
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir.getAbsolutePath());
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.getName().matches("[0-9]{2}(\\.a)?") && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f.getAbsolutePath());
                }
            }
        }

        for (int i = 0; i < tests.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = tests.get(i);
            validator.validate(input);
            String answer = run(true, input);
            String expected = run(false, input);
            if (!answer.equals(expected)) {
                throw new IllegalStateException("Тест " + name + " (" + input + "): solver = " + answer
                        + ", brute = " + expected);
            }
            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            System.out.println(name + ": " + input + " -> " + answer);
        }
    }

    /**
     * Строка из len (от 5 до 10) цифр, у которой есть хотя бы одна расстановка со значением 2027:
     * случайное начало со случайными знаками, а последнее число подбирается так, чтобы сумма стала 2027.
     */
    static String makeReachable(Random r, int len) {
        while (true) {
            int last = Math.min(len - 1, 3 + r.nextInt(len - 3));
            int p = len - last;
            StringBuilder s = new StringBuilder();
            long sum = 0;
            int sign = 1;
            long cur = 0;
            for (int i = 0; i < p; i++) {
                int digit = r.nextInt(10);
                s.append(digit);
                int op = i == 0 ? 0 : r.nextInt(3);
                if (op == 0) {
                    cur = cur * 10 + digit;
                } else {
                    sum += sign * cur;
                    sign = op == 1 ? 1 : -1;
                    cur = digit;
                }
            }
            sum += sign * cur;
            long v = Math.abs(2027 - sum);
            String tail = Long.toString(v);
            if (tail.length() > last) {
                continue;
            }
            while (tail.length() < last) {
                tail = "0" + tail;
            }
            return s + tail;
        }
    }

    static String run(boolean reference, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        Scanner in = new Scanner(input);
        if (reference) {
            solver.solve(in, out);
        } else {
            brute.solve(in, out);
        }
        out.flush();
        return bytes.toString();
    }
}
