import java.io.ByteArrayInputStream;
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
 * Генератор тестов задачи "E - Ровер-доставщик". Запуск из каталога problemE.
 * <p>
 * 01 — пример 1: FFR, K = 4 (поворот 90 за проход, ровер вернулся в старт, максимум в середине пути)
 * 02 — пример 2: FLFR, K = 3 (поворот 0, ровер уходит всё дальше)
 * 03 — минимум: F, K = 1
 * 04 — один поворот без движения: L, K = 1
 * 05 — нет F, поворот 90, K = 10^9
 * 06 — нет F, поворот 0, K = 10^9
 * 07 — переполнение int на короткой программе: FFF, K = 10^9 (ответ 3 * 10^9)
 * 08 — поворот 0, смещение за проход 0, максимум внутри прохода
 * 09 — поворот 0, смещение «назад»: максимум в ПЕРВОМ проходе, а не в последнем
 * 10 — поворот 0, максимум внутри ПОСЛЕДНЕГО прохода, а не в его конце
 * 11 — поворот 180, K нечётно (конец = конец первого прохода)
 * 12 — поворот 180, K = 10^9 (чётно), случайная программа
 * 13 — поворот 90, K = 2
 * 14 — поворот 270, K = 3
 * 15 — поворот 90, K = 10^9 (K mod 4 = 0), случайная программа
 * 16 — поворот 270, K mod 4 = 3, случайная программа
 * 17 — поворот 90, K mod 4 = 1, случайная программа
 * 18..20 — случайные маленькие тесты (сверены с перебором)
 * 21 — максимальный: случайная программа |S| = 10^5 с поворотом 0, K = 10^9
 * 22 — максимальный: S = F * 10^5, K = 10^9 (ответ 10^14)
 * 23 — максимальный: поворот 0, обе координаты отрицательные порядка -5 * 10^13
 * 24 — максимальный: поворот 0, смещение 0 (путь «туда и обратно»), максимум внутри прохода, K = 10^9
 * 25 — |S| = 10^5, K = 1000, поворот 0, максимум в первом проходе (сверен с перебором)
 * 26 — максимальный: поворот 90, |S| = 10^5, K = 10^9
 * 27 — максимальный: поворот 180, |S| = 10^5, K = 10^9 - 1
 * 28 — максимальный: поворот 270, |S| = 10^5, K = 10^9 - 2
 * 29 — максимальный: только повороты R * 10^5 (поворот 0), K = 10^9
 * 30 — |S| = 10^5, K = 1, случайная программа (сверен с перебором)
 */
public class generator {

    private static final long BRUTE_LIMIT = 200000000L;
    private static final int MAX_LEN = 100000;
    private static final long MAX_K = 1000000000L;

    private static final Random rnd = new Random(20261121L);

    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();

        tests.add(test("FFR", 4));
        tests.add(test("FLFR", 3));
        tests.add(test("F", 1));
        tests.add(test("L", 1));
        tests.add(test("R", MAX_K));
        tests.add(test("LRRLLLRR", MAX_K));
        tests.add(test("FFF", MAX_K));
        tests.add(test("FFFFFRRFFFFFRR", 7));
        tests.add(test(rep('F', 100) + "RR" + rep('F', 101) + "RR", 50));
        tests.add(test("FRFFFFFRRFFFFFR", 1000));
        tests.add(test("FFRFFFRF", 7));
        tests.add(test(random(1000, 2, 0.6), MAX_K));
        tests.add(test("FFFFRFF", 2));
        tests.add(test("FFLFFFRFFL", 3));
        tests.add(test(random(2000, 1, 0.6), MAX_K));
        tests.add(test(random(2000, 3, 0.6), 999999999L));
        tests.add(test(random(2000, 1, 0.6), 999999997L));
        tests.add(test(random(5, -1, 0.5), 9));
        tests.add(test(random(12, -1, 0.6), 37));
        tests.add(test(random(20, 0, 0.6), 50));
        tests.add(test(random(MAX_LEN, 0, 0.6), MAX_K));
        tests.add(test(rep('F', MAX_LEN), MAX_K));
        tests.add(test("L" + rep('F', 49998) + "L" + rep('F', 49998) + "RR", MAX_K));
        tests.add(test(thereAndBack(MAX_LEN), MAX_K));
        tests.add(test(rep('F', 49996) + "RR" + rep('F', 50000) + "RR", 1000));
        tests.add(test(random(MAX_LEN, 1, 0.6), MAX_K));
        tests.add(test(random(MAX_LEN, 2, 0.6), MAX_K - 1));
        tests.add(test(random(MAX_LEN, 3, 0.6), MAX_K - 2));
        tests.add(test(rep('R', MAX_LEN), MAX_K));
        tests.add(test(random(MAX_LEN, -1, 0.5), 1));

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IllegalStateException("не удалось создать " + dir.getAbsolutePath());
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.delete()) {
                    throw new IllegalStateException("не удалось удалить " + f.getAbsolutePath());
                }
            }
        }

        for (int i = 0; i < tests.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = tests.get(i);
            try {
                validator.validate(input);
            } catch (RuntimeException e) {
                throw new IllegalStateException("тест " + name + " некорректен: " + e.getMessage(), e);
            }
            String answer = run(input, false);
            if (bruteAllowed(input)) {
                String expected = run(input, true);
                if (!expected.equals(answer)) {
                    throw new IllegalStateException("тест " + name + ": solver = [" + answer + "], brute = [" + expected + "]");
                }
            }
            write(new File(dir, name), input);
            write(new File(dir, name + ".a"), answer);
            System.out.println(name + ": " + answer.replace("\r\n", " | "));
        }
    }

    private static String test(String s, long k) {
        return s + "\r\n" + k;
    }

    private static String rep(char c, int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static int turn(char c) {
        return c == 'R' ? 1 : c == 'L' ? 3 : 0;
    }

    private static char randomCommand(double fProb) {
        if (rnd.nextDouble() < fProb) {
            return 'F';
        }
        return rnd.nextBoolean() ? 'L' : 'R';
    }

    /**
     * Случайная программа длины n с итоговым поворотом d (в четвертях по часовой стрелке);
     * d = -1 — поворот любой.
     */
    private static String random(int n, int d, double fProb) {
        while (true) {
            StringBuilder sb = new StringBuilder(n);
            int total = 0;
            for (int i = 0; i < n; i++) {
                char c = randomCommand(fProb);
                sb.append(c);
                total += turn(c);
            }
            if (d < 0) {
                return sb.toString();
            }
            int tail = Math.min(n, 3);
            for (int attempt = 0; attempt < 100; attempt++) {
                int t = total;
                for (int i = n - tail; i < n; i++) {
                    t -= turn(sb.charAt(i));
                }
                for (int i = n - tail; i < n; i++) {
                    char c = randomCommand(fProb);
                    sb.setCharAt(i, c);
                    t += turn(c);
                }
                total = t;
                if (total % 4 == d) {
                    return sb.toString();
                }
            }
        }
    }

    /**
     * Программа длины n (n делится на 2, n &gt;= 4): случайный путь, разворот на 180,
     * тот же путь в обратную сторону, снова разворот. Итог: смещение 0, поворот 0.
     */
    private static String thereAndBack(int n) {
        int m = (n - 4) / 2;
        StringBuilder path = new StringBuilder(m);
        for (int i = 0; i < m; i++) {
            path.append(rnd.nextDouble() < 0.8 ? 'F' : (rnd.nextBoolean() ? 'L' : 'R'));
        }
        StringBuilder sb = new StringBuilder(n);
        sb.append(path).append("RR");
        for (int i = m - 1; i >= 0; i--) {
            char c = path.charAt(i);
            sb.append(c == 'L' ? 'R' : c == 'R' ? 'L' : 'F');
        }
        sb.append("RR");
        return sb.toString();
    }

    private static boolean bruteAllowed(String input) {
        String[] lines = input.split("\r\n");
        return (long) lines[0].length() * Long.parseLong(lines[1]) <= BRUTE_LIMIT;
    }

    private static String run(String input, boolean useBrute) {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (Scanner in = new Scanner(new ByteArrayInputStream(input.getBytes(StandardCharsets.US_ASCII)));
             PrintStream out = new PrintStream(buf, true)) {
            if (useBrute) {
                brute.solve(in, out);
            } else {
                solver.solve(in, out);
            }
        }
        String text = new String(buf.toByteArray(), StandardCharsets.US_ASCII);
        text = text.replace("\r\n", "\n").trim();
        return text.replace("\n", "\r\n");
    }

    private static void write(File f, String content) throws IOException {
        Files.write(f.toPath(), content.getBytes(StandardCharsets.US_ASCII));
    }
}
