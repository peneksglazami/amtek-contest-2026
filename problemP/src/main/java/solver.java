import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "P - Лазертаг роботов".
 * <p>
 * Строим граф видимости, проверяя знаки векторных произведений.
 * Получается неориентированный граф видимости. Первое число ответа — число его рёбер,
 * второе — длина кратчайшего пути от робота 1 до робота N (BFS), либо -1.
 * Время O(N^2 * (M + 1)), память O(N^2 + M).
 */
public class solver {

    public static void main(String[] args) {
        try (Scanner in = new Scanner(System.in)) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int m = in.nextInt();
        int[] x = new int[n];
        int[] y = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.nextInt();
            y[i] = in.nextInt();
        }
        int[] wx1 = new int[m];
        int[] wy1 = new int[m];
        int[] wx2 = new int[m];
        int[] wy2 = new int[m];
        for (int i = 0; i < m; i++) {
            wx1[i] = in.nextInt();
            wy1[i] = in.nextInt();
            wx2[i] = in.nextInt();
            wy2[i] = in.nextInt();
        }

        boolean[][] see = new boolean[n][n];
        int pairs = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                boolean blocked = false;
                for (int k = 0; k < m; k++) {
                    if (segmentsIntersect(x[i], y[i], x[j], y[j], wx1[k], wy1[k], wx2[k], wy2[k])) {
                        blocked = true;
                        break;
                    }
                }
                if (!blocked) {
                    see[i][j] = true;
                    see[j][i] = true;
                    pairs++;
                }
            }
        }

        int[] dist = new int[n];
        for (int i = 0; i < n; i++) {
            dist[i] = -1;
        }
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        queue[tail++] = 0;
        dist[0] = 0;
        while (head < tail) {
            int v = queue[head++];
            for (int u = 0; u < n; u++) {
                if (see[v][u] && dist[u] < 0) {
                    dist[u] = dist[v] + 1;
                    queue[tail++] = u;
                }
            }
        }
        out.print(pairs + " " + dist[n - 1]);
    }

    // Нулевых векторных произведений по условию нет.
    private static boolean segmentsIntersect(int ax, int ay, int bx, int by,
                                             int cx, int cy, int dx, int dy) {
        long o1 = orient(ax, ay, bx, by, cx, cy);
        long o2 = orient(ax, ay, bx, by, dx, dy);
        long o3 = orient(cx, cy, dx, dy, ax, ay);
        long o4 = orient(cx, cy, dx, dy, bx, by);
        return (o1 < 0) != (o2 < 0) && (o3 < 0) != (o4 < 0);
    }

    private static long orient(long ax, long ay, long bx, long by, long cx, long cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }
}
