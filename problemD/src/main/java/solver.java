import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "D - Змейка".
 * <p>
 * Прямое моделирование: тело змейки хранится очередью номеров клеток на массиве
 * (голова в конце, хвост в начале), занятость клеток — булевым массивом поля.
 * Каждый ход обрабатывается за O(1), итого O(N*M + A + Q).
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
        int r = in.nextInt() - 1;
        int c = in.nextInt() - 1;
        int a = in.nextInt();
        int[] apple = new int[a];
        for (int i = 0; i < a; i++) {
            int ar = in.nextInt() - 1;
            int ac = in.nextInt() - 1;
            apple[i] = ar * m + ac;
        }
        String moves = in.next();
        int q = moves.length();

        boolean[] busy = new boolean[n * m];
        int[] body = new int[q + 1];
        int tail = 0;
        int head = 0;
        body[0] = r * m + c;
        busy[body[0]] = true;
        int next = 0;

        for (int i = 0; i < q; i++) {
            char d = moves.charAt(i);
            if (d == 'U') {
                r--;
            } else if (d == 'D') {
                r++;
            } else if (d == 'L') {
                c--;
            } else {
                c++;
            }
            int len = head - tail + 1;
            if (r < 0 || r >= n || c < 0 || c >= m) {
                out.println(len + " " + (i + 1));
                return;
            }
            int cell = r * m + c;
            if (next < a && apple[next] == cell) {
                next++;
            } else {
                busy[body[tail++]] = false;
            }
            if (busy[cell]) {
                out.println(len + " " + (i + 1));
                return;
            }
            busy[cell] = true;
            body[++head] = cell;
        }
        out.println((head - tail + 1) + " 0");
    }
}
