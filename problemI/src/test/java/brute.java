import java.io.PrintStream;
import java.util.Scanner;

/** I — Новогодние ленты. */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int k = in.nextInt();
        int[] a = new int[n];
        int max = 0;
        for (int i = 0; i < n; i++) {
            a[i] = in.nextInt();
            max = Math.max(max, a[i]);
        }
        for (int size = max; size > 0; size--) {
            long count = 0;
            for (int length : a) {
                count += length / size;
            }
            if (count >= k) {
                out.println(size);
                return;
            }
        }
        out.println(0);
    }
}
