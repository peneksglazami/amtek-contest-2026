import java.io.PrintStream;
import java.util.Scanner;

/** B — Снежная серия. */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int j = i;
            while (j < s.length() && s.charAt(j) == '1') {
                j++;
            }
            best = Math.max(best, j - i);
        }
        out.println(best);
    }
}
