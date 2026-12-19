import java.io.PrintStream;
import java.util.Scanner;

/** Решение задачи «Тайный Санта». */
public class solver {
    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int m = in.nextInt();
        if (m != n) {
            out.println("NO");
            return;
        }

        boolean[] gives = new boolean[n + 1];
        boolean[] receives = new boolean[n + 1];
        for (int i = 0; i < m; i++) {
            int giver = in.nextInt();
            int recipient = in.nextInt();
            if (giver == recipient || gives[giver] || receives[recipient]) {
                out.println("NO");
                return;
            }
            gives[giver] = true;
            receives[recipient] = true;
        }
        out.println("YES");
    }
}
