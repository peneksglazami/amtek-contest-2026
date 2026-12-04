import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Генератор тестов задачи "H - Новогодняя гирлянда". Запуск из каталога problemH.
 * <p>
 * Тесты (вход "N T / p_1..p_N" -&gt; что проверяет):
 * <pre>
 * 01  2 100 / 6 7 -&gt; 28 2            пример 1
 * 02  3 12 / 2 3 4 -&gt; 8 1            пример 2: 4 кратно 2 и ничего не добавляет
 * 03  1 1 / 1 -&gt; 1 1                 минимальный вход
 * 04  1 1 / 10^9 -&gt; 0 0              p &gt; T, гирлянда ни разу не мигнула
 * 05  1 10^18 / 1 -&gt; 10^18 10^18     максимальный ответ
 * 06  1 10^18 / 10^9                 N = 1, максимальные T и p
 * 07  15 10^18 / 1 x15               одинаковые периоды. Сумма вкладов одноэлементных подмножеств не помещается в long
 * 08  15 10^18 / 999999937 x15       одинаковые большие простые p_i
 * 09  15 10^18 / 15 наибольших простых &lt; 10^9   НОК пар &lt;= T, НОК троек переполняет long
 * 10  15 10^18 / простые 2..47       НОК всех = 614889782588491410 &lt;= T, «момент» ровно один
 * 11  15 10^18 / простые 3..53       произведение всех больше Long.MAX_VALUE, «моментов» нет
 * 12  15 10^18 / 2^1..2^15           p_i делят друг друга (цепочка)
 * 13  15 10^18 / 2^20 * нечётные 1..29   произведение переполняет long, а НОК всех ~1.5*10^17
 * 14  15 10^18 / 1 и 14 больших чисел     p_i = 1 среди прочих: светится каждую секунду
 * 15  2 999999937*999999929 / они же      НОК всех ровно T
 * 16  2 999999937*999999929-1 / они же    НОК всех ровно T + 1
 * 17  15 10^18 / 10^9-14..10^9       подряд идущие числа: НОК пар около 10^18, часть пар с общим делителем
 * 18  15 999 / случайные 1000..10^9  T меньше всех p_i
 * 19  15 1 / 1 и 14 случайных        T = 1, ответ 1 0
 * 20  15 10^6 / случайные 2..50      много повторов и делителей, сверено с перебором
 * 21  5 10^5 / случайные 1..1000     случайный маленький, сверен с перебором
 * 22  15 720720 / делители 720720    НОК всех делит T, сверено с перебором
 * 23  12 случайное T &lt;= 2*10^6 / случайные 1..3000   случайный маленький, сверен с перебором
 * 24  15 10^18 / случайные 1..10^9   максимальный случайный
 * 25  15 случайное ~10^18 / случайные 1..10^5   много подмножеств с НОК &lt;= T
 * 26  15 10^18 / делители 2^a*3^b*5^c (с повторами)   делимость и повторы при большом T
 * 27  15 НОК всех / попарные произведения простых   T равно НОК всех p_i (~7.9*10^16), «момент» ровно один
 * 28  15 10^18-1 / 2..16             «перебор по секундам» при T = 10^18 - 1, сверено подсчётом по периоду
 * </pre>
 */
public class generator {

    private static final long MAX_T = 1000000000000000000L;
    private static final long MAX_P = 1000000000L;
    private static final long BRUTE_LIMIT = 2000000L;
    private static final long PERIOD_LIMIT = 2000000L;

    private static final List<String> inputs = new ArrayList<>();
    private static final List<String> expected = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        Random rnd = new Random(20261231L);

        add(100, new long[]{6, 7}, "28 2");
        add(12, new long[]{2, 3, 4}, "8 1");
        add(1, new long[]{1}, "1 1");
        add(1, new long[]{MAX_P}, "0 0");
        add(MAX_T, new long[]{1}, MAX_T + " " + MAX_T);
        add(MAX_T, new long[]{MAX_P}, "1000000000 1000000000");
        add(MAX_T, repeat(1, 15), MAX_T + " " + MAX_T);
        add(MAX_T, repeat(999999937L, 15), null);
        add(MAX_T, largestPrimesBelow(MAX_P, 15), null);
        add(MAX_T, firstPrimesFrom(2, 15), null);
        add(MAX_T, firstPrimesFrom(3, 15), null);

        long[] powers = new long[15];
        for (int i = 0; i < 15; i++) {
            powers[i] = 1L << (i + 1);
        }
        add(MAX_T, powers, null);

        long[] odd = new long[15];
        for (int i = 0; i < 15; i++) {
            odd[i] = (1L << 20) * (2 * i + 1);
        }
        add(MAX_T, odd, null);

        long[] withOne = new long[15];
        withOne[0] = 1;
        for (int i = 1; i < 15; i++) {
            withOne[i] = MAX_P / 2 + rnd.nextInt((int) (MAX_P / 2) + 1);
        }
        shuffle(withOne, rnd);
        add(MAX_T, withOne, MAX_T + " 0");

        long a = 999999937L;
        long b = 999999929L;
        add(a * b, new long[]{a, b}, null);
        add(a * b - 1, new long[]{a, b}, null);

        long[] consecutive = new long[15];
        for (int i = 0; i < 15; i++) {
            consecutive[i] = MAX_P - 14 + i;
        }
        add(MAX_T, consecutive, null);

        long[] large = new long[15];
        for (int i = 0; i < 15; i++) {
            large[i] = 1000 + rnd.nextInt((int) (MAX_P - 1000) + 1);
        }
        add(999, large, "0 0");

        long[] tiny = new long[15];
        tiny[0] = 1;
        for (int i = 1; i < 15; i++) {
            tiny[i] = 2 + rnd.nextInt((int) MAX_P - 1);
        }
        shuffle(tiny, rnd);
        add(1, tiny, "1 0");

        add(1000000, randomArray(rnd, 15, 2, 50), null);
        add(100000, randomArray(rnd, 5, 1, 1000), null);

        List<Long> divisors = divisorsOf(720720);
        long[] div = new long[15];
        for (int i = 0; i < 15; i++) {
            div[i] = divisors.get(rnd.nextInt(divisors.size()));
        }
        add(720720, div, null);

        add(1 + rnd.nextInt((int) BRUTE_LIMIT), randomArray(rnd, 12, 1, 3000), null);
        add(MAX_T, randomArray(rnd, 15, 1, MAX_P), null);
        add(MAX_T - rnd.nextInt(1000000000), randomArray(rnd, 15, 1, 100000), null);

        long[] smooth = new long[15];
        for (int i = 0; i < 15; i++) {
            long v = 1;
            int e2 = rnd.nextInt(10);
            int e3 = rnd.nextInt(7);
            int e5 = rnd.nextInt(5);
            for (int k = 0; k < e2; k++) {
                v *= 2;
            }
            for (int k = 0; k < e3; k++) {
                v *= 3;
            }
            for (int k = 0; k < e5; k++) {
                v *= 5;
            }
            smooth[i] = v;
        }
        smooth[3] = smooth[7];
        smooth[11] = smooth[7];
        add(MAX_T, smooth, null);

        long[] lcmT = {12, 18, 35, 44, 65, 77, 85, 95, 119, 133, 161, 23 * 29, 31 * 37, 41 * 43, 60};
        add(lcmAll(lcmT).longValue(), lcmT, null);

        long[] small = new long[15];
        for (int i = 0; i < 15; i++) {
            small[i] = i + 2;
        }
        add(MAX_T - 1, small, null);

        if (inputs.size() < 15 || inputs.size() > 30) {
            throw new IllegalStateException("Ожидалось от 15 до 30 тестов, получилось " + inputs.size());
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

        for (int i = 0; i < inputs.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = inputs.get(i);
            validator.validate(input);

            String answer = run(input, false);
            if (expected.get(i) != null && !answer.equals(expected.get(i))) {
                throw new IllegalStateException("Тест " + name + ": эталон выдал " + answer
                        + ", ожидалось " + expected.get(i));
            }
            String big = byBigInteger(input);
            if (!answer.equals(big)) {
                throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", BigInteger " + big);
            }
            String checks = "BigInteger";
            String period = byPeriod(input);
            if (period != null) {
                if (!answer.equals(period)) {
                    throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", по периоду " + period);
                }
                checks += ", период";
            }
            if (new Scanner(input).skip("\\s*[0-9]+").nextLong() <= BRUTE_LIMIT) {
                String bruteAnswer = run(input, true);
                if (!answer.equals(bruteAnswer)) {
                    throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", перебор " + bruteAnswer);
                }
                checks += ", перебор";
            }

            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            String head = input.substring(0, input.indexOf('\r'));
            System.out.println(name + ": " + head + " -> " + answer + "  [" + checks + "]");
        }
    }

    private static void add(long t, long[] p, String answer) {
        StringBuilder sb = new StringBuilder();
        sb.append(p.length).append(' ').append(t).append("\r\n");
        for (int i = 0; i < p.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(p[i]);
        }
        inputs.add(sb.toString());
        expected.add(answer);
    }

    private static long[] repeat(long value, int count) {
        long[] res = new long[count];
        for (int i = 0; i < count; i++) {
            res[i] = value;
        }
        return res;
    }

    private static long[] randomArray(Random rnd, int n, long lo, long hi) {
        long[] res = new long[n];
        for (int i = 0; i < n; i++) {
            res[i] = lo + rnd.nextInt((int) (hi - lo + 1));
        }
        return res;
    }

    private static void shuffle(long[] arr, Random rnd) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            long tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    private static boolean isPrime(long x) {
        if (x < 2) {
            return false;
        }
        for (long d = 2; d * d <= x; d++) {
            if (x % d == 0) {
                return false;
            }
        }
        return true;
    }

    private static long[] largestPrimesBelow(long limit, int count) {
        long[] res = new long[count];
        long x = limit;
        for (int i = count - 1; i >= 0; i--) {
            do {
                x--;
            } while (!isPrime(x));
            res[i] = x;
        }
        return res;
    }

    private static long[] firstPrimesFrom(long from, int count) {
        long[] res = new long[count];
        long x = from;
        for (int i = 0; i < count; i++) {
            while (!isPrime(x)) {
                x++;
            }
            res[i] = x++;
        }
        return res;
    }

    private static List<Long> divisorsOf(long x) {
        List<Long> res = new ArrayList<>();
        for (long d = 1; d <= x; d++) {
            if (x % d == 0) {
                res.add(d);
            }
        }
        return res;
    }

    private static BigInteger lcmAll(long[] p) {
        BigInteger l = BigInteger.ONE;
        for (long v : p) {
            BigInteger bv = BigInteger.valueOf(v);
            l = l.divide(l.gcd(bv)).multiply(bv);
        }
        return l;
    }

    private static long[] readP(Scanner in, int n) {
        long[] p = new long[n];
        for (int i = 0; i < n; i++) {
            p[i] = in.nextLong();
        }
        return p;
    }

    /**
     * Независимая проверка: включения-исключения с точным НОК в BigInteger, без отсечений.
     */
    private static String byBigInteger(String input) {
        Scanner in = new Scanner(input);
        int n = in.nextInt();
        BigInteger t = BigInteger.valueOf(in.nextLong());
        long[] p = readP(in, n);
        BigInteger any = BigInteger.ZERO;
        for (int mask = 1; mask < (1 << n); mask++) {
            List<Long> sub = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1) {
                    sub.add(p[i]);
                }
            }
            long[] arr = new long[sub.size()];
            for (int i = 0; i < arr.length; i++) {
                arr[i] = sub.get(i);
            }
            BigInteger term = t.divide(lcmAll(arr));
            any = sub.size() % 2 == 1 ? any.add(term) : any.subtract(term);
        }
        return any + " " + t.divide(lcmAll(p));
    }

    /**
     * Независимая проверка для любого T, если НОК всех p_i (период гирлянды) мал:
     * перебираем секунды одного периода L и секунды остатка T mod L.
     */
    private static String byPeriod(String input) {
        Scanner in = new Scanner(input);
        int n = in.nextInt();
        long t = in.nextLong();
        long[] p = readP(in, n);
        BigInteger bl = lcmAll(p);
        if (bl.compareTo(BigInteger.valueOf(PERIOD_LIMIT)) > 0) {
            return null;
        }
        long l = bl.longValue();
        long rest = t % l;
        long anyPeriod = 0;
        long anyRest = 0;
        for (long k = 1; k <= l; k++) {
            boolean lit = false;
            for (long v : p) {
                if (k % v == 0) {
                    lit = true;
                }
            }
            if (lit) {
                anyPeriod++;
                if (k <= rest) {
                    anyRest++;
                }
            }
        }
        long full = t / l;
        return (full * anyPeriod + anyRest) + " " + full;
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
