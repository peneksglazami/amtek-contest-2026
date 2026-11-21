import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "A - Дубайский шоколад".
 * <p>
 * Любой кусок плитки — прямоугольник a x b, где a &lt;= N, b &lt;= M (с точностью до поворота),
 * и любой такой прямоугольник получается не более чем за два разлома. Поэтому ответ:
 * 0 — если K = N*M; 1 — если K &lt; N*M и K делится на N или на M (полоса во всю ширину/длину);
 * 2 — если K = x*y, где x &lt;= min(N, M), y &lt;= max(N, M); иначе -1.
 * Меньший множитель x не превосходит ни min(N, M), ни sqrt(K), поэтому перебор
 * занимает O(min(N, M, sqrt(K))) операций.
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        long n = in.nextLong();
        long m = in.nextLong();
        long k = in.nextLong();
        out.print(answer(n, m, k));
    }

    private static int answer(long n, long m, long k) {
        long area = n * m;
        if (k == area) {
            return 0;
        }
        if (k > area) {
            return -1;
        }
        if (k % n == 0 || k % m == 0) {
            return 1;
        }
        long small = Math.min(n, m);
        long big = Math.max(n, m);
        for (long x = 1; x <= small && x * x <= k; x++) {
            if (k % x == 0 && k / x <= big) {
                return 2;
            }
        }
        return -1;
    }
}
