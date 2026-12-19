import java.io.PrintStream;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

/**
 * Переборное решение задачи "H - Лабубомат": перебираем длину L = 1..n и начало i = 1..n
 * и явно собираем множество фигурок в коробках i, i+1, ..., i+L-1 по кругу.
 * Первая подошедшая пара (L, i) и есть ответ. O(n^3).
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        int n = s.length();
        Set<Character> all = new HashSet<>();
        for (int i = 0; i < n; i++) {
            all.add(s.charAt(i));
        }
        for (int len = 1; len <= n; len++) {
            for (int start = 1; start <= n; start++) {
                Set<Character> got = new HashSet<>();
                for (int k = 0; k < len; k++) {
                    int box = (start - 1 + k) % n + 1;
                    got.add(s.charAt(box - 1));
                }
                if (got.equals(all)) {
                    out.print(len + " " + start);
                    return;
                }
            }
        }
        throw new IllegalStateException("ответ не найден");
    }
}
