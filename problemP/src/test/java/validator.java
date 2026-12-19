/**
 * Валидатор входа задачи "P - Лазертаг роботов".
 * <p>
 * Первая строка "N M", затем ровно N строк "x y" и M строк "x1 y1 x2 y2".
 * Числа целые, через один пробел, без ведущих нулей (в том числе без "-0").
 * Строки разделены CRLF, перевода строки в конце файла нет.
 * 2 &lt;= N &lt;= 50, 0 &lt;= M &lt;= 50, каждая координата от -10000 до 10000.
 * Все точки различны, никакие три не лежат на одной прямой.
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
        int n = parse(first[0], 2, 50, "N");
        int m = parse(first[1], 0, 50, "M");
        if (lines.length != 1 + n + m) {
            throw new IllegalArgumentException("ожидалось " + (1 + n + m) + " строк, получено " + lines.length);
        }
        int[] xs = new int[n + 2 * m];
        int[] ys = new int[xs.length];
        int count = 0;
        for (int i = 0; i < n + m; i++) {
            String[] tokens = split(lines[i + 1], i < n ? 2 : 4, i + 2);
            for (int j = 0; j < tokens.length; j += 2) {
                int x = parse(tokens[j], MIN_COORD, MAX_COORD, "x");
                int y = parse(tokens[j + 1], MIN_COORD, MAX_COORD, "y");
                if (!canAdd(xs, ys, count, x, y)) {
                    throw new IllegalArgumentException("Совпадение точек или три точки на прямой в строке " + (i + 2));
                }
                xs[count] = x;
                ys[count++] = y;
            }
        }
    }

    static boolean canAdd(int[] xs, int[] ys, int count, int x, int y) {
        for (int i = 0; i < count; i++) {
            int dx = xs[i] - x, dy = ys[i] - y;
            if (dx == 0 && dy == 0) {
                return false;
            }
            for (int j = 0; j < i; j++) {
                if (dx * (ys[j] - y) == dy * (xs[j] - x)) {
                    return false;
                }
            }
        }
        return true;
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
}
