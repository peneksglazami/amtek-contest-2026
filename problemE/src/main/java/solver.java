import java.io.PrintStream;
import java.util.Scanner;

/** E — Снежная пушка. Перебор мест установки за O(N²). */
public class solver {
    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int radius = in.nextInt();
        int[] x = new int[n];
        int[] y = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.nextInt();
            y[i] = in.nextInt();
        }

        int best = 0;
        int number = 0;
        for (int i = 0; i < n; i++) {
            int count = 0;
            for (int j = 0; j < n; j++) {
                int dx = x[i] - x[j];
                int dy = y[i] - y[j];
                if (dx * dx + dy * dy <= radius * radius) {
                    count++;
                }
            }
            if (count > best) {
                best = count;
                number = i + 1;
            }
        }
        out.println(number + " " + best);
    }
}
