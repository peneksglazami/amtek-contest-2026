import java.io.PrintStream;
import java.util.Scanner;

/** A — Мандарины. */
public class solver {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int k = in.nextInt();
        out.println(n / k + " " + n % k);
    }
}
