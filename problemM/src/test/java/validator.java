/**
 * Валидатор входа задачи "M - Змейка".
 * <p>
 * Формат: строки через CRLF (допускается и LF), без перевода строки в конце файла,
 * токены в строке разделены ровно одним пробелом.
 * <pre>
 * N M R C          1 &lt;= N, M &lt;= 1000, 1 &lt;= R &lt;= N, 1 &lt;= C &lt;= M
 * A                0 &lt;= A &lt;= 100000
 * X_i Y_i          (A строк) 1 &lt;= X_i &lt;= N, 1 &lt;= Y_i &lt;= M
 * S                1 &lt;= |S| &lt;= 100000, символы U, D, L, R
 * </pre>
 * Гарантия: каждое яблоко в момент появления стоит в клетке, не занятой змейкой
 * (проверяется моделированием игры).
 */
public class validator {

    static final int MAX_NM = 1000;
    static final int MAX_A = 100000;
    static final int MAX_Q = 100000;

    static void validate(String input) {
        if (input.replace("\r\n", "").indexOf('\r') >= 0) {
            fail("одиночный символ CR");
        }
        String text = input.replace("\r\n", "\n");
        if (text.endsWith("\n")) {
            fail("перевод строки в конце файла");
        }
        String[] lines = text.split("\n", -1);
        if (lines.length < 3) {
            fail("слишком мало строк: " + lines.length);
        }

        String[] t = tokens(lines[0], 4, 1);
        int n = num(t[0], 1, MAX_NM, "N");
        int m = num(t[1], 1, MAX_NM, "M");
        int r = num(t[2], 1, n, "R");
        int c = num(t[3], 1, m, "C");

        int a = num(tokens(lines[1], 1, 2)[0], 0, MAX_A, "A");
        if (lines.length != a + 3) {
            fail("ожидалось строк: " + (a + 3) + ", найдено: " + lines.length);
        }
        int[] ax = new int[a];
        int[] ay = new int[a];
        for (int i = 0; i < a; i++) {
            String[] p = tokens(lines[2 + i], 2, 3 + i);
            ax[i] = num(p[0], 1, n, "X_" + (i + 1));
            ay[i] = num(p[1], 1, m, "Y_" + (i + 1));
        }

        String s = lines[a + 2];
        if (s.length() < 1 || s.length() > MAX_Q) {
            fail("длина строки ходов вне [1, " + MAX_Q + "]: " + s.length());
        }
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch != 'U' && ch != 'D' && ch != 'L' && ch != 'R') {
                fail("недопустимый символ хода в позиции " + (i + 1) + ": код " + (int) ch);
            }
        }

        checkApples(n, m, r - 1, c - 1, ax, ay, s);
    }

    /** Моделирует игру и проверяет, что каждое появившееся яблоко стоит в свободной клетке. */
    private static void checkApples(int n, int m, int r, int c, int[] ax, int[] ay, String s) {
        int a = ax.length;
        boolean[] busy = new boolean[n * m];
        int[] body = new int[s.length() + 1];
        int tail = 0;
        int head = 0;
        body[0] = r * m + c;
        busy[body[0]] = true;
        int next = 0;
        if (a > 0 && busy[(ax[0] - 1) * m + ay[0] - 1]) {
            fail("яблоко 1 появляется в клетке змейки");
        }
        for (int i = 0; i < s.length(); i++) {
            char d = s.charAt(i);
            if (d == 'U') r--;
            if (d == 'D') r++;
            if (d == 'L') c--;
            if (d == 'R') c++;
            if (r < 0 || r >= n || c < 0 || c >= m) {
                return;
            }
            int cell = r * m + c;
            boolean eat = next < a && (ax[next] - 1) * m + ay[next] - 1 == cell;
            if (eat) {
                next++;
            } else {
                busy[body[tail++]] = false;
            }
            if (busy[cell]) {
                return;
            }
            busy[cell] = true;
            body[++head] = cell;
            if (eat && next < a && busy[(ax[next] - 1) * m + ay[next] - 1]) {
                fail("яблоко " + (next + 1) + " появляется (после хода " + (i + 1) + ") в клетке змейки");
            }
        }
    }

    private static String[] tokens(String line, int count, int lineNo) {
        String[] t = line.split(" ", -1);
        if (t.length != count) {
            fail("строка " + lineNo + ": ожидалось токенов " + count + ", найдено " + t.length + " (лишние пробелы?)");
        }
        return t;
    }

    private static int num(String s, int lo, int hi, String name) {
        if (!s.matches("0|[1-9][0-9]{0,8}")) {
            fail(name + ": не целое число в каноническом виде: '" + s + "'");
        }
        long v = Long.parseLong(s);
        if (v < lo || v > hi) {
            fail(name + " = " + v + " вне диапазона [" + lo + ", " + hi + "]");
        }
        return (int) v;
    }

    private static void fail(String msg) {
        throw new IllegalArgumentException("Некорректный вход: " + msg);
    }
}
