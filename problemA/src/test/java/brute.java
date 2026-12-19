import java.io.PrintStream;
import java.util.Scanner;

/** A — Мандарины. */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int left = in.nextInt();
        int k = in.nextInt();
        int rounds = 0;
        while (left >= k) {
            left -= k;
            rounds++;
        }
        out.println(rounds + " " + left);
    }
}
