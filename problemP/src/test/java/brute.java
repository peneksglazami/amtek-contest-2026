import java.io.PrintStream;
import java.util.Scanner;

/**
 * Переборное решение задачи "P - Лазертаг роботов".
 * <p>
 * Пересечение отрезков считается независимо от эталона: через параметры s, t
 * на отрезках (система на векторных произведениях) и ограничивающий прямоугольник
 * в коллинеарном случае. Кратчайший путь — алгоритм Флойда, а не BFS.
 * Годится и для максимальных ограничений: O(N^2 * M + N^3).
 */
public class brute {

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

        int inf = 1000000;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = inf;
            }
            dist[i][i] = 0;
        }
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
                    dist[i][j] = 1;
                    dist[j][i] = 1;
                    pairs++;
                }
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] >= inf) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (dist[k][j] >= inf) {
                        continue;
                    }
                    int through = dist[i][k] + dist[k][j];
                    if (through < dist[i][j]) {
                        dist[i][j] = through;
                    }
                }
            }
        }
        int transfers = dist[0][n - 1] >= inf ? -1 : dist[0][n - 1];
        out.print(pairs + " " + transfers);
    }

    /**
     * A + s*(B-A) = C + t*(D-C), s и t лежат на [0, 1].
     * s = cross(C-A, D-C) / cross(B-A, D-C),
     * t = cross(C-A, B-A) / cross(B-A, D-C).
     * При нулевом знаменателе отрезки параллельны: общая точка есть только у
     * коллинеарных отрезков с пересекающимися проекциями на оси.
     */
    private static boolean segmentsIntersect(long ax, long ay, long bx, long by,
                                             long cx, long cy, long dx, long dy) {
        long vx = bx - ax;
        long vy = by - ay;
        long wx = dx - cx;
        long wy = dy - cy;
        long px = cx - ax;
        long py = cy - ay;
        long den = cross(vx, vy, wx, wy);
        if (den == 0) {
            if (cross(vx, vy, px, py) != 0) {
                return false;
            }
            return overlap(ax, bx, cx, dx) && overlap(ay, by, cy, dy);
        }
        long sNum = cross(px, py, wx, wy);
        long tNum = cross(px, py, vx, vy);
        if (den < 0) {
            den = -den;
            sNum = -sNum;
            tNum = -tNum;
        }
        return sNum >= 0 && sNum <= den && tNum >= 0 && tNum <= den;
    }

    private static long cross(long ax, long ay, long bx, long by) {
        return ax * by - ay * bx;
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
