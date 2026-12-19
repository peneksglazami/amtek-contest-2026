import java.io.PrintStream;
import java.util.Scanner;

/** B — Снежная серия. */
public class solver {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        String days = in.next();
        int best = 0, current = 0;
        for (int i = 0; i < days.length(); i++) {
            current = days.charAt(i) == '1' ? current + 1 : 0;
            best = Math.max(best, current);
        }
        out.println(best);
    }
}
