import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "I - Лазертаг роботов".
 * <p>
 * Для каждой пары роботов и каждой стены проверяется пересечение двух замкнутых
 * отрезков через векторные произведения: обычное пересечение (включая касание конца)
 * и отдельно наложение коллинеарных отрезков. Вещественная арифметика не используется.
 * Получается неориентированный граф видимости. Первое число ответа — число его рёбер,
 * второе — длина кратчайшего пути от робота 1 до робота N (BFS), либо -1.
 * Время O(N^2 * M), память O(N^2).
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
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

    /**
     * Замкнутые отрезки AB и CD имеют общую точку (касание и наложение тоже).
     * Координаты по модулю не больше 10^4, векторные произведения помещаются в long.
     */
    private static boolean segmentsIntersect(int ax, int ay, int bx, int by,
                                             int cx, int cy, int dx, int dy) {
        long o1 = orient(ax, ay, bx, by, cx, cy);
        long o2 = orient(ax, ay, bx, by, dx, dy);
        if (o1 == 0 && o2 == 0) {
            return overlap(ax, bx, cx, dx) && overlap(ay, by, cy, dy);
        }
        long o3 = orient(cx, cy, dx, dy, ax, ay);
        long o4 = orient(cx, cy, dx, dy, bx, by);
        return sign(o1) != sign(o2) && sign(o3) != sign(o4);
    }

    private static long orient(long ax, long ay, long bx, long by, long cx, long cy) {
        return cross(bx - ax, by - ay, cx - ax, cy - ay);
    }

    private static long cross(long ax, long ay, long bx, long by) {
        return ax * by - ay * bx;
    }

    private static int sign(long value) {
        if (value < 0) {
            return -1;
        }
        if (value > 0) {
            return 1;
        }
        return 0;
    }

    private static boolean overlap(long a, long b, long c, long d) {
        if (a > b) {
            long t = a;
            a = b;
            b = t;
        }
        if (c > d) {
            long t = c;
            c = d;
            d = t;
        }
        return Math.max(a, c) <= Math.min(b, d);
    }
}
