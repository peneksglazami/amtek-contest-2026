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
 * Генератор тестов задачи "A - Дубайский шоколад". Запуск из каталога problemA.
 * <p>
 * Тесты (вход "N M K" -> ответ):
 * <pre>
 * 01  4 6 9 -> 2              пример 1: квадрат 3x3, K не делится ни на N, ни на M
 * 02  4 6 18 -> 1             пример 2: полоса 3x6, K делится только на M
 * 03  3 5 14 -> -1            пример 3: K &lt; N*M, но 14 = 2*7 и 7 &gt; 5
 * 04  1 1 1 -> 0              минимальный вход
 * 05  1 1 2 -> -1             минимальная плитка, K &gt; N*M
 * 06  2 2 1 -> 2              минимальный случай ответа 2
 * 07  2 3 6 -> 0              K = N*M на маленькой плитке
 * 08  3 4 24 -> -1            K = 2*N*M делится и на N, и на M, но больше площади
 * 09  6 6 25 -> 2             K = 5^2 — квадрат простого числа (граница цикла до sqrt(K))
 * 10  7 13 91 -> 0            K = N*M, простые стороны
 * 11  1 1000000 999999 -> 1   N = 1, K = N*M - 1
 * 12  1000000 1 1 -> 1        M = 1, K = 1
 * 13  1 1000000 1000000 -> 0  вытянутая плитка целиком
 * 14  10^6 10^6 10^12 -> 0    все значения максимальны
 * 15  10^6 10^6 10^12-1 -> -1 K = N*M - 1 на квадратной плитке
 * 16  10^6 10^6 999999*10^6 -> 1  K = N*(M-1), переполнение int
 * 17  10^6 10^6 1 -> 2        одна долька из максимальной плитки
 * 18  10^6 10^6 999999^2 -> 2 K = (N-1)*(M-1)
 * 19  10^6 10^6 999983^2 -> 2 квадрат простого, K не делится на N
 * 20  10^6 10^6 999999999989 -> -1  K — наибольшее простое &lt;= 10^12 (тест на время)
 * 21  10^6 10^6 999983*1000003 -> -1  произведение двух простых, одно чуть больше 10^6
 * 22  10^6 10^6 2*1000003 -> -1   маленький K на огромной плитке, но не помещается
 * 23  999999 10^6 10^12 -> -1     K делится на M, но K/M &gt; N (K &gt; N*M)
 * 24  999983 999979 999983*999979 -> 0  K = N*M, простые стороны
 * 25  10^6 999999 999999*999998 -> 1    K делится только на M
 * 26  10 10^6 11*999983 -> -1     вытянутая плитка, K &lt; N*M, оба множителя не влезают
 * 27  10^6 8 7*999983 -> 2        прямоугольник 999983x7 помещается только «поперёк» (N &gt; M)
 * 28  1000 10^6 999*999999 -> 2   вытянутая плитка, прямоугольник (N-1)x(M-1)
 * 29  случайный маленький -> 1    сверен с перебором
 * 30  случайный большой -> 1      K = N*c, c &lt; M
 * </pre>
 */
public class generator {

    private static final long MAX_NM = 1000000L;
    private static final int BRUTE_LIMIT = 60;

    private static final List<String> inputs = new ArrayList<>();
    private static final List<String> expected = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        long e6 = MAX_NM;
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
        add(1, e6, e6 - 1, "1");
        add(e6, 1, 1, "1");
        add(1, e6, e6, "0");
        add(e6, e6, e6 * e6, "0");
        add(e6, e6, e6 * e6 - 1, "-1");
        add(e6, e6, e6 * (e6 - 1), "1");
        add(e6, e6, 1, "2");
        add(e6, e6, (e6 - 1) * (e6 - 1), "2");
        add(e6, e6, 999983L * 999983L, "2");
        add(e6, e6, 999999999989L, "-1");
        add(e6, e6, 999983L * 1000003L, "-1");
        add(e6, e6, 2L * 1000003L, "-1");
        add(e6 - 1, e6, e6 * e6, "-1");
        add(999983, 999979, 999983L * 999979L, "0");
        add(e6, 999999, 999999L * 999998L, "1");
        add(10, e6, 11L * 999983L, "-1");
        add(e6, 8, 7L * 999983L, "2");
        add(1000, e6, 999L * 999999L, "2");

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
        long n30 = 500000 + rnd.nextInt(500001);
        long m30 = 500000 + rnd.nextInt(500001);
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
