import java.io.PrintStream;
import java.util.Scanner;

/**
 * Прямое моделирование задачи "J - Коллаж" на массиве строк.
 * Каждая команда собирает новую таблицу из кусков старой, без сокращений по модулю заранее:
 * сдвиг считается через вырезание префикса, половинки склеиваются конкатенацией.
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        int h = in.nextInt();
        int w = in.nextInt();
        in.nextLine();
        String[] rows = new String[h];
        for (int r = 0; r < h; r++) {
            rows[r] = in.nextLine();
        }
        int q = Integer.parseInt(in.nextLine().trim());
        for (int i = 0; i < q; i++) {
            rows = apply(rows, in.nextLine());
        }
        for (int r = 0; r < rows.length; r++) {
            if (r > 0) {
                out.print('\n');
            }
            out.print(rows[r]);
        }
    }

    private static String[] apply(String[] rows, String command) {
        if (command.equals("R")) {
            return rotate(rows);
        }
        if (command.equals("F")) {
            return flip(rows);
        }
        if (command.equals("S")) {
            return cutVertical(rows);
        }
        if (command.equals("T")) {
            return cutHorizontal(rows);
        }
        long k = Long.parseLong(command.substring(2));
        if (command.charAt(0) == 'X') {
            return shiftRows(rows, (int) (k % rows[0].length()));
        }
        return shiftColumns(rows, (int) (k % rows.length));
    }

    private static String[] rotate(String[] rows) {
        int h = rows.length;
        int w = rows[0].length();
        String[] next = new String[w];
        for (int c = 0; c < w; c++) {
            StringBuilder line = new StringBuilder();
            for (int r = h - 1; r >= 0; r--) {
                line.append(rows[r].charAt(c));
            }
            next[c] = line.toString();
        }
        return next;
    }

    private static String[] flip(String[] rows) {
        String[] next = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            next[r] = new StringBuilder(rows[r]).reverse().toString();
        }
        return next;
    }

    private static String[] shiftRows(String[] rows, int shift) {
        String[] next = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            next[r] = rows[r].substring(shift) + rows[r].substring(0, shift);
        }
        return next;
    }

    private static String[] shiftColumns(String[] rows, int shift) {
        String[] next = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            next[r] = rows[(r + shift) % rows.length];
        }
        return next;
    }

    private static String[] cutVertical(String[] rows) {
        int left = (rows[0].length() + 1) / 2;
        String[] next = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            next[r] = rows[r].substring(left) + rows[r].substring(0, left);
        }
        return next;
    }

    private static String[] cutHorizontal(String[] rows) {
        int top = (rows.length + 1) / 2;
        String[] next = new String[rows.length];
        int pos = 0;
        for (int r = top; r < rows.length; r++) {
            next[pos++] = rows[r];
        }
        for (int r = 0; r < top; r++) {
            next[pos++] = rows[r];
        }
        return next;
    }
}
