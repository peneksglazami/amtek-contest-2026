import java.io.PrintStream;
import java.util.Scanner;

/**
 * Переборное решение задачи "B - Six-Seven": перебирает число семёрок b от 0 до N / 7,
 * остаток должен делиться на 6. Работает за O(N), годится только для маленьких N.
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        long n = in.nextLong();
        long count = 0;
        long best = -1;
        for (long b = 0; 7 * b <= n; b++) {
            long rest = n - 7 * b;
            if (rest % 6 == 0) {
                long a = rest / 6;
                count++;
                if (best == -1 || a + b < best) {
                    best = a + b;
                }
            }
        }
        out.println(count + " " + best);
    }
}
