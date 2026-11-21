import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "E - Ровер-доставщик".
 * <p>
 * Моделируем один проход программы: смещение (dx, dy) и итоговый поворот d.
 * Если d != 0, то через 4 прохода ровер возвращается в исходное положение и направление,
 * поэтому для максимума достаточно промоделировать min(K, 4) прохода, а конечная точка —
 * положение после K mod 4 проходов.
 * Если d = 0, то в k-м проходе (k = 0..K-1) ровер после j-й команды стоит в точке P_j + k * (dx, dy);
 * функция |x| + |y| выпукла по k, поэтому максимум достигается в первом или в последнем проходе.
 * Сложность O(|S|).
 */
public class solver {

    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {1, 0, -1, 0};

    private static long x;
    private static long y;
    private static int dir;
    private static long best;

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        long k = in.nextLong();

        x = 0;
        y = 0;
        dir = 0;
        best = 0;
        pass(s);
        long dx = x;
        long dy = y;
        int d = dir;

        long endX;
        long endY;
        if (d == 0) {
            endX = k * dx;
            endY = k * dy;
            if (k > 1) {
                x = (k - 1) * dx;
                y = (k - 1) * dy;
                dir = 0;
                pass(s);
            }
        } else {
            long[] px = new long[5];
            long[] py = new long[5];
            px[1] = dx;
            py[1] = dy;
            int passes = (int) Math.min(k, 4);
            for (int i = 2; i <= passes; i++) {
                pass(s);
                px[i] = x;
                py[i] = y;
            }
            endX = px[(int) (k % 4)];
            endY = py[(int) (k % 4)];
        }

        out.println(endX + " " + endY);
        out.println(best);
    }

    private static void pass(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 'F') {
                x += DX[dir];
                y += DY[dir];
                best = Math.max(best, Math.abs(x) + Math.abs(y));
            } else if (c == 'L') {
                dir = (dir + 3) % 4;
            } else {
                dir = (dir + 1) % 4;
            }
        }
    }
}
