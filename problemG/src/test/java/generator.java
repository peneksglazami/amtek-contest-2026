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
 * 01–03 примеры, 04–10 маленькие плитки и невозможные размеры.
 * 11–18 одна строка, один столбец, предельная площадь и соседние размеры.
 * 19–28 простые множители, ориентация прямоугольника и полосы. 29–30 случайные полосы.
 */
public class generator {

    private static final long MAX_NM = 500L;
    private static final int BRUTE_LIMIT = 60;

    private static final List<String> inputs = new ArrayList<>();
    private static final List<String> expected = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        long side = MAX_NM;
        add(4, 6, 9, "2");
        add(4, 6, 18, "1");
        add(3, 5, 14, "-1");
        add(1, 1, 1, "0");
        add(1, 1, 2, "-1");
        add(2, 2, 1, "2");
        add(2, 3, 6, "0");
        add(3, 4, 24, "-1");
        add(6, 6, 25, "2");
        add(7, 13, 91, "0");
        add(1, side, side - 1, "1");
        add(side, 1, 1, "1");
        add(1, side, side, "0");
        add(side, side, side * side, "0");
        add(side, side, side * side - 1, "-1");
        add(side, side, side * (side - 1), "1");
        add(side, side, 1, "2");
        add(side, side, (side - 1) * (side - 1), "2");
        add(side, side, 491L * 491L, "2");
        add(side, side, 249989L, "-1");
        add(side, side, 491L * 503L, "-1");
        add(side, side, 2L * 503L, "-1");
        add(side - 1, side, side * side, "-1");
        add(491, 487, 491L * 487L, "0");
        add(side, 499, 499L * 498L, "1");
        add(10, side, 11L * 449L, "-1");
        add(side, 8, 7L * 491L, "2");
        add(100, side, 99L * 499L, "2");

        Random rnd = new Random(20260101L);
        while (true) {
            long n = 2 + rnd.nextInt(19);
            long m = 2 + rnd.nextInt(19);
            long k = 1 + rnd.nextInt((int) (n * m));
            if ((k % n == 0) != (k % m == 0) && k / Math.min(n, m) > 1 && n != m) {
                add(n, m, k, "1");
                break;
            }
        }
        long n30 = 250 + rnd.nextInt(251);
        long m30 = 250 + rnd.nextInt(251);
        long c30 = 1 + rnd.nextInt((int) (m30 - 1));
        add(n30, m30, n30 * c30, "1");

        if (inputs.size() != 30) {
            throw new IllegalStateException("Ожидалось ровно 30 тестов, получилось " + inputs.size());
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir);
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f);
                }
            }
        }

        int[] counts = new int[4];
        for (int i = 0; i < inputs.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = inputs.get(i);
            validator.validate(input);

            String answer = run(input, false);
            if (!answer.equals(expected.get(i))) {
                throw new IllegalStateException("Тест " + name + ": эталон выдал " + answer
                        + ", ожидалось " + expected.get(i));
            }
            String byRectangles = String.valueOf(byRectangles(input));
            if (!answer.equals(byRectangles)) {
                throw new IllegalStateException("Тест " + name + ": эталон " + answer
                        + ", перебор прямоугольников " + byRectangles);
            }
            if (isSmall(input)) {
                String bruteAnswer = run(input, true);
                if (!answer.equals(bruteAnswer)) {
                    throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", перебор " + bruteAnswer);
                }
            }
            counts[answer.equals("-1") ? 3 : Integer.parseInt(answer)]++;

            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            System.out.println(name + ": " + input + " -> " + answer);
        }
        System.out.println("Ответ 0: " + counts[0] + ", 1: " + counts[1] + ", 2: " + counts[2] + ", -1: " + counts[3]);
    }

    private static void add(long n, long m, long k, String answer) {
        inputs.add(n + " " + m + " " + k);
        expected.add(answer);
    }

    private static boolean isSmall(String input) {
        Scanner in = new Scanner(input);
        return in.nextLong() <= BRUTE_LIMIT && in.nextLong() <= BRUTE_LIMIT;
    }

    /**
     * Независимая проверка: кусок a x b вырезается из плитки N x M ровно за
     * [a &lt; N] + [b &lt; M] разломов; берём минимум по всем a, делящим K. O(N).
     */
    private static int byRectangles(String input) {
        Scanner in = new Scanner(input);
        long n = in.nextLong();
        long m = in.nextLong();
        long k = in.nextLong();
        int best = -1;
        for (long a = 1; a <= n; a++) {
            if (k % a == 0 && k / a <= m) {
                int breaks = (a < n ? 1 : 0) + (k / a < m ? 1 : 0);
                if (best < 0 || breaks < best) {
                    best = breaks;
                }
            }
        }
        return best;
    }

    private static String run(String input, boolean useBrute) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        Scanner in = new Scanner(input);
        if (useBrute) {
            brute.solve(in, out);
        } else {
            solver.solve(in, out);
        }
        out.flush();
        return new String(bytes.toByteArray(), StandardCharsets.US_ASCII);
    }
}
