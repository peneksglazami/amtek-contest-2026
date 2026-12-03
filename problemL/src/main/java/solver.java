import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

/** Решение задачи «Упаковка подарков». */
public class solver {
    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        int[][] boxes = new int[n][3];
        for (int[] box : boxes) {
            for (int side = 0; side < 3; side++) {
                box[side] = in.nextInt();
            }
            Arrays.sort(box);
        }
        Arrays.sort(boxes, Comparator.comparingInt(box -> box[0]));

        int[] longest = new int[n];
        int answer = 1;
        for (int i = 0; i < n; i++) {
            longest[i] = 1;
            for (int j = 0; j < i; j++) {
                if (boxes[j][0] < boxes[i][0] && boxes[j][1] < boxes[i][1] && boxes[j][2] < boxes[i][2]) {
                    longest[i] = Math.max(longest[i], longest[j] + 1);
                }
            }
            answer = Math.max(answer, longest[i]);
        }
        out.println(answer);
    }
}
