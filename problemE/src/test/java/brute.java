import java.io.PrintStream;
import java.util.Scanner;

/** Проверяем каждую неупорядоченную пару один раз, обновляя оба счётчика. */
public class brute {
    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int r = in.nextInt();
        int[] x = new int[n];
        int[] y = new int[n];
        int[] count = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.nextInt();
            y[i] = in.nextInt();
            count[i] = 1;
            for (int j = 0; j < i; j++) {
                if (Math.hypot(x[i] - x[j], y[i] - y[j]) <= r) {
                    count[i]++;
                    count[j]++;
                }
            }
        }
        int best = n - 1;
        for (int i = n - 2; i >= 0; i--) {
            if (count[i] >= count[best]) {
                best = i;
            }
        }
        out.println((best + 1) + " " + count[best]);
    }
}
