import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Переборное решение задачи "A - Дубайский шоколад" для маленьких N и M.
 * <p>
 * Поиск в ширину по размерам куска, который Маша держит в руках: из куска h x w одним
 * разломом получается кусок h' x w (1 &lt;= h' &lt; h) или h x w' (1 &lt;= w' &lt; w).
 * Остальные куски ломать бесполезно. Ответ — расстояние до ближайшего куска площади K.
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int n = (int) in.nextLong();
        int m = (int) in.nextLong();
        long k = in.nextLong();

        int[][] dist = new int[n + 1][m + 1];
        for (int[] row : dist) {
            Arrays.fill(row, -1);
        }
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        dist[n][m] = 0;
        queue.add(new int[]{n, m});
        int res = -1;
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int h = cur[0];
            int w = cur[1];
            if ((long) h * w == k) {
                res = dist[h][w];
                break;
            }
            for (int h2 = 1; h2 < h; h2++) {
                if (dist[h2][w] < 0) {
                    dist[h2][w] = dist[h][w] + 1;
                    queue.add(new int[]{h2, w});
                }
            }
            for (int w2 = 1; w2 < w; w2++) {
                if (dist[h][w2] < 0) {
                    dist[h][w2] = dist[h][w] + 1;
                    queue.add(new int[]{h, w2});
                }
            }
        }
        out.print(res);
    }
}
