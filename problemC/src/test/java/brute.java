import java.io.PrintStream;
import java.util.Scanner;

public class brute {
    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int m = in.nextInt();
        int[] givers = new int[m];
        int[] recipients = new int[m];
        for (int i = 0; i < m; i++) {
            givers[i] = in.nextInt();
            recipients[i] = in.nextInt();
            if (givers[i] == recipients[i]) {
                out.println("NO");
                return;
            }
        }
        for (int person = 1; person <= n; person++) {
            int given = 0;
            int received = 0;
            for (int i = 0; i < m; i++) {
                if (givers[i] == person) {
                    given++;
                }
                if (recipients[i] == person) {
                    received++;
                }
            }
            if (given != 1 || received != 1) {
                out.println("NO");
                return;
            }
        }
        out.println("YES");
    }
}
