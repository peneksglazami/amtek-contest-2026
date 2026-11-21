/**
 * Валидатор входа задачи "J - Лазертаг роботов".
 * <p>
 * Первая строка "N M", затем ровно N строк "x y" и M строк "x1 y1 x2 y2".
 * Числа целые, через один пробел, без ведущих нулей (в том числе без "-0").
 * Строки разделены CRLF, перевода строки в конце файла нет.
 * 2 &lt;= N &lt;= 100, 0 &lt;= M &lt;= 100, каждая координата от -10000 до 10000.
 * Роботы попарно различны и не лежат на стенах (концы стены и стена-точка тоже считаются).
 */
public class validator {

    private static final int MIN_COORD = -10000;
    private static final int MAX_COORD = 10000;
    private static final String NUM = "(?:0|-?[1-9]\\d*)";

    static void validate(String input) {
        if (input.endsWith("\r") || input.endsWith("\n")) {
            throw new IllegalArgumentException("лишний перевод строки в конце файла");
        }
        String stripped = input.replace("\r\n", "");
        if (stripped.indexOf('\r') >= 0 || stripped.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("строки должны разделяться CRLF");
        }
        String[] lines = input.split("\r\n", -1);
        if (lines.length == 0) {
            throw new IllegalArgumentException("пустой файл");
        }
        String[] first = split(lines[0], 2, 1);
        int n = parse(first[0], 2, 100, "N");
        int m = parse(first[1], 0, 100, "M");
        if (lines.length != 1 + n + m) {
            throw new IllegalArgumentException("ожидалось " + (1 + n + m) + " строк, получено " + lines.length);
        }
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            String[] pair = split(lines[i + 1], 2, i + 2);
            xs[i] = parse(pair[0], MIN_COORD, MAX_COORD, "x[" + (i + 1) + "]");
            ys[i] = parse(pair[1], MIN_COORD, MAX_COORD, "y[" + (i + 1) + "]");
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (xs[i] == xs[j] && ys[i] == ys[j]) {
                    throw new IllegalArgumentException("роботы " + (i + 1) + " и " + (j + 1) + " совпадают");
                }
            }
        }
        for (int k = 0; k < m; k++) {
            String[] wall = split(lines[1 + n + k], 4, 2 + n + k);
            int x1 = parse(wall[0], MIN_COORD, MAX_COORD, "стена " + (k + 1) + " x1");
            int y1 = parse(wall[1], MIN_COORD, MAX_COORD, "стена " + (k + 1) + " y1");
            int x2 = parse(wall[2], MIN_COORD, MAX_COORD, "стена " + (k + 1) + " x2");
            int y2 = parse(wall[3], MIN_COORD, MAX_COORD, "стена " + (k + 1) + " y2");
            for (int i = 0; i < n; i++) {
                if (pointOnSegment(xs[i], ys[i], x1, y1, x2, y2)) {
                    throw new IllegalArgumentException("робот " + (i + 1) + " лежит на стене " + (k + 1));
                }
            }
        }
    }

    private static String[] split(String line, int count, int lineNo) {
        String pattern = NUM + "( " + NUM + "){" + (count - 1) + "}";
        if (!line.matches(pattern)) {
            throw new IllegalArgumentException("строка " + lineNo + ": ожидалось " + count
                    + " целых чисел через пробел: \"" + line + "\"");
        }
        return line.split(" ");
    }

    private static int parse(String token, int min, int max, String name) {
        if ((token.length() > 1 && token.charAt(0) == '0') || token.startsWith("-0")) {
            throw new IllegalArgumentException(name + " с ведущим нулём: " + token);
        }
        if (token.length() > 6) {
            throw new IllegalArgumentException(name + " слишком длинное: " + token);
        }
        int value = Integer.parseInt(token);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " = " + value + " вне диапазона [" + min + ", " + max + "]");
        }
        return value;
    }

    private static boolean pointOnSegment(long px, long py, long ax, long ay, long bx, long by) {
        if (cross(bx - ax, by - ay, px - ax, py - ay) != 0) {
            return false;
        }
        return overlap(px, px, ax, bx) && overlap(py, py, ay, by);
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
