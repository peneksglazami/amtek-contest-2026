import java.io.PrintStream;
import java.util.Scanner;

/** I — Новогодние ленты. */
public class solver {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int k = in.nextInt();
        int[] lengths = new int[n];
        int low = 0, high = 1;
        for (int i = 0; i < n; i++) {
            lengths[i] = in.nextInt();
            high = Math.max(high, lengths[i] + 1);
        }
        while (high - low > 1) {
            int mid = (low + high) / 2;
            long pieces = 0;
            for (int length : lengths) {
                pieces += length / mid;
            }
            if (pieces >= k) {
                low = mid;
            } else {
                high = mid;
            }
        }
        out.println(low);
    }
}
