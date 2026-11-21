import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "C - Сделай 2027".
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    private static final long TARGET = 2027;

    private static int[] d;
    private static long count;

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        d = new int[s.length()];
        for (int i = 0; i < s.length(); i++) {
            d[i] = s.charAt(i) - '0';
        }
        count = 0;
        dfs(1, 0, 1, d[0]);
        out.print(count);
    }

    /**
     * @param i    индекс следующей цифры
     * @param sum  сумма уже законченных слагаемых (со знаками)
     * @param sign знак текущего слагаемого
     * @param cur  модуль текущего (ещё не законченного) слагаемого
     */
    private static void dfs(int i, long sum, int sign, long cur) {
        if (i == d.length) {
            if (sum + sign * cur == TARGET) {
                count++;
            }
            return;
        }
        dfs(i + 1, sum, sign, cur * 10 + d[i]);
        dfs(i + 1, sum + sign * cur, 1, d[i]);
        dfs(i + 1, sum + sign * cur, -1, d[i]);
    }
}
