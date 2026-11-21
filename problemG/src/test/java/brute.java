import java.io.PrintStream;
import java.util.Scanner;

/**
 * Переборное решение задачи "G - Рилсы на перемене" для маленьких N.
 * <p>
 * Перебираем, после скольких роликов k (0..N) Петя убирает телефон, и для каждого из первых k
 * роликов — досмотреть его или свайпнуть (2^k вариантов). Вариант подходит, если суммарное
 * время не больше T. O(2^N * N).
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        long total = in.nextLong();
        long[] d = new long[n];
        long[] f = new long[n];
        for (int i = 0; i < n; i++) {
            d[i] = in.nextLong();
            f[i] = in.nextLong();
        }
        long best = 0;
        for (int k = 0; k <= n; k++) {
            for (int mask = 0; mask < (1 << k); mask++) {
                long time = 0;
                long fun = 0;
                for (int i = 0; i < k; i++) {
                    if ((mask >> i & 1) == 1) {
                        time += d[i];
                        fun += f[i];
                    } else {
                        time += 1;
                    }
                }
                if (time <= total && fun > best) {
                    best = fun;
                }
            }
        }
        out.print(best);
    }
}
