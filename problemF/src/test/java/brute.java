import java.io.PrintStream;
import java.util.Scanner;

/**
 * Перебор для задачи "F - Ровер-доставщик": прямая симуляция всех K * |S| команд.
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        long k = in.nextLong();
        int[] dx = {0, 1, 0, -1};
        int[] dy = {1, 0, -1, 0};
        long x = 0;
        long y = 0;
        int dir = 0;
        long best = 0;
        for (long pass = 0; pass < k; pass++) {
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == 'F') {
                    x += dx[dir];
                    y += dy[dir];
                } else if (c == 'L') {
                    dir = (dir + 3) % 4;
                } else if (c == 'R') {
                    dir = (dir + 1) % 4;
                }
                best = Math.max(best, Math.abs(x) + Math.abs(y));
            }
        }
        out.println(x + " " + y);
        out.println(best);
    }
}
