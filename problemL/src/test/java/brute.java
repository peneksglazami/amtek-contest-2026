import java.io.PrintStream;
import java.util.Scanner;

public class brute {
    static void solve(Scanner in, PrintStream out) {
        int[][] boxes = new int[in.nextInt()][3];
        for (int[] box : boxes) {
            for (int side = 0; side < 3; side++) {
                box[side] = in.nextInt();
            }
        }
        int answer = 1;
        for (int[] box : boxes) {
            answer = Math.max(answer, longestFrom(box, boxes));
        }
        out.println(answer);
    }

    private static int longestFrom(int[] inner, int[][] boxes) {
        int best = 1;
        for (int[] outer : boxes) {
            if (fits(inner, outer)) {
                best = Math.max(best, 1 + longestFrom(outer, boxes));
            }
        }
        return best;
    }

    private static boolean fits(int[] inner, int[] outer) {
        for (int first = 0; first < 3; first++) {
            for (int second = 0; second < 3; second++) {
                if (first != second && inner[0] < outer[first] && inner[1] < outer[second]
                        && inner[2] < outer[3 - first - second]) {
                    return true;
                }
            }
        }
        return false;
    }
}
