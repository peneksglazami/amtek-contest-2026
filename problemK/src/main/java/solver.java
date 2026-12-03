import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/** Решение задачи «Тайный Санта». */
public class solver {
    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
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
