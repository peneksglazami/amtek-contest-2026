import java.io.PrintStream;
import java.util.Scanner;

/**
 * Переборное решение задачи "O - Новогодняя гирлянда" для маленьких T.
 * <p>
 * Проходим по всем секундам 1..T и для каждой проверяем каждую лампочку. O(T * N).
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        long t = in.nextLong();
        long[] p = new long[n];
        for (int i = 0; i < n; i++) {
            p[i] = in.nextLong();
        }
        long any = 0;
        long all = 0;
        for (long k = 1; k <= t; k++) {
            int lit = 0;
            for (int i = 0; i < n; i++) {
                if (k % p[i] == 0) {
                    lit++;
                }
            }
            if (lit > 0) {
                any++;
            }
            if (lit == n) {
                all++;
            }
        }
        out.print(any + " " + all);
    }
}
