import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Переборное решение задачи "M - Змейка": тело змейки — список клеток,
 * столкновение с телом ищется линейным проходом по списку. O(Q * длина змейки).
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int m = in.nextInt();
        int r = in.nextInt();
        int c = in.nextInt();
        int a = in.nextInt();
        int[] ar = new int[a];
        int[] ac = new int[a];
        for (int i = 0; i < a; i++) {
            ar[i] = in.nextInt();
            ac[i] = in.nextInt();
        }
        String moves = in.next();

        // body.get(0) — хвост, последний элемент — голова
        List<int[]> body = new ArrayList<>();
        body.add(new int[]{r, c});
        int next = 0;
        for (int i = 0; i < moves.length(); i++) {
            int[] h = body.get(body.size() - 1);
            int nr = h[0];
            int nc = h[1];
            char d = moves.charAt(i);
            if (d == 'U') nr--;
            if (d == 'D') nr++;
            if (d == 'L') nc--;
            if (d == 'R') nc++;
            int lenBefore = body.size();
            if (nr < 1 || nr > n || nc < 1 || nc > m) {
                out.println(lenBefore + " " + (i + 1));
                return;
            }
            boolean eat = next < a && ar[next] == nr && ac[next] == nc;
            if (eat) {
                next++;
            } else {
                body.remove(0);
            }
            for (int[] p : body) {
                if (p[0] == nr && p[1] == nc) {
                    out.println(lenBefore + " " + (i + 1));
                    return;
                }
            }
            body.add(new int[]{nr, nc});
        }
        out.println(body.size() + " 0");
    }
}
