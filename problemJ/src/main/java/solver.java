import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "K - Коллаж".
 * <p>
 * Каждая команда переписывает таблицу заново: поворот, отражение, циклический сдвиг
 * строк или столбцов и склейка половинок. Сдвиг на k позиций считается по модулю
 * текущей стороны, поэтому большие k не требуют цикла из k шагов.
 * На одну команду уходит O(H*W) действий, всего O(Q*H*W).
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int h = in.nextInt();
        int w = in.nextInt();
        in.nextLine();
        char[][] grid = new char[h][w];
        for (int r = 0; r < h; r++) {
            String row = in.nextLine();
            for (int c = 0; c < w; c++) {
                grid[r][c] = row.charAt(c);
            }
        }
        int q = Integer.parseInt(in.nextLine().trim());
        for (int i = 0; i < q; i++) {
            grid = apply(grid, in.nextLine());
        }
        for (int r = 0; r < grid.length; r++) {
            if (r > 0) {
                out.print('\n');
            }
            out.print(new String(grid[r]));
        }
    }

    private static char[][] apply(char[][] grid, String command) {
        if (command.equals("R")) {
            return rotate(grid);
        }
        if (command.equals("F")) {
            return flip(grid);
        }
        if (command.equals("S")) {
            return cutVertical(grid);
        }
        if (command.equals("T")) {
            return cutHorizontal(grid);
        }
        long k = Long.parseLong(command.substring(2));
        if (command.charAt(0) == 'X') {
            return shiftRows(grid, (int) (k % grid[0].length));
        }
        return shiftColumns(grid, (int) (k % grid.length));
    }

    /** Поворот на 90 градусов по часовой стрелке. */
    private static char[][] rotate(char[][] grid) {
        int h = grid.length;
        int w = grid[0].length;
        char[][] next = new char[w][h];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                next[c][h - 1 - r] = grid[r][c];
            }
        }
        return next;
    }

    private static char[][] flip(char[][] grid) {
        int h = grid.length;
        int w = grid[0].length;
        char[][] next = new char[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                next[r][c] = grid[r][w - 1 - c];
            }
        }
        return next;
    }

    private static char[][] shiftRows(char[][] grid, int shift) {
        int h = grid.length;
        int w = grid[0].length;
        char[][] next = new char[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                next[r][c] = grid[r][(c + shift) % w];
            }
        }
        return next;
    }

    private static char[][] shiftColumns(char[][] grid, int shift) {
        int h = grid.length;
        int w = grid[0].length;
        char[][] next = new char[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w; c++) {
                next[r][c] = grid[(r + shift) % h][c];
            }
        }
        return next;
    }

    /** Правая половина (уже, если ширина нечётная) встаёт слева. */
    private static char[][] cutVertical(char[][] grid) {
        int h = grid.length;
        int w = grid[0].length;
        int left = (w + 1) / 2;
        char[][] next = new char[h][w];
        for (int r = 0; r < h; r++) {
            for (int c = 0; c < w - left; c++) {
                next[r][c] = grid[r][left + c];
            }
            for (int c = 0; c < left; c++) {
                next[r][w - left + c] = grid[r][c];
            }
        }
        return next;
    }

    /** Нижняя половина (уже, если высота нечётная) встаёт сверху. */
    private static char[][] cutHorizontal(char[][] grid) {
        int h = grid.length;
        int w = grid[0].length;
        int top = (h + 1) / 2;
        char[][] next = new char[h][w];
        for (int r = 0; r < h - top; r++) {
            for (int c = 0; c < w; c++) {
                next[r][c] = grid[top + r][c];
            }
        }
        for (int r = 0; r < top; r++) {
            for (int c = 0; c < w; c++) {
                next[h - top + r][c] = grid[r][c];
            }
        }
        return next;
    }
}
