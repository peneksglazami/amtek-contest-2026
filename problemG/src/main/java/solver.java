import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Решение задачи "G - Рилсы на перемене".
 * <p>
 * Динамика по роликам: cur[t] — наибольшее веселье, если первые i роликов уже досмотрены
 * или свайпнуты и на них ушло ровно t секунд (-1 — так потратить время нельзя).
 * Ролик i + 1 либо свайпается (t + 1), либо досматривается (t + d, +f). Остановиться можно
 * после любого ролика, поэтому ответ — максимум по всем слоям и всем t &lt;= T.
 * Время O(N*T), память O(T). Сумма не превосходит min(N, T) * 10^6 = 10^9.
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int total = in.nextInt();
        long[] cur = new long[total + 1];
        long[] next = new long[total + 1];
        Arrays.fill(cur, -1);
        cur[0] = 0;
        long best = 0;
        for (int i = 0; i < n; i++) {
            int d = in.nextInt();
            long f = in.nextLong();
            next[0] = -1;
            for (int t = 1; t <= total; t++) {
                long value = cur[t - 1];
                if (t >= d && cur[t - d] >= 0 && cur[t - d] + f > value) {
                    value = cur[t - d] + f;
                }
                next[t] = value;
                if (value > best) {
                    best = value;
                }
            }
            long[] tmp = cur;
            cur = next;
            next = tmp;
        }
        out.print(best);
    }
}
