/**
 * Валидатор входа задачи "H - Новогодняя гирлянда".
 * <p>
 * Формат: первая строка "N T", вторая строка — N чисел p_i через один пробел.
 * Все числа целые, без ведущих нулей; 1 &lt;= N &lt;= 15, 1 &lt;= T &lt;= 10^18, 1 &lt;= p_i &lt;= 10^9.
 * Строки разделены CRLF; допускается только CRLF в конце файла.
 */
public class validator {

    static void validate(String input) {
        String text = input;
        if (text.endsWith("\r\n")) {
            text = text.substring(0, text.length() - 2);
        }
        String[] lines = text.split("\r\n", -1);
        if (lines.length != 2) {
            throw new IllegalArgumentException("Ожидалось ровно две строки, получилось " + lines.length);
        }
        if (!lines[0].matches("[0-9]+ [0-9]+")) {
            throw new IllegalArgumentException("Первая строка должна содержать два числа: \"" + lines[0] + "\"");
        }
        String[] head = lines[0].split(" ");
        long n = parse(head[0], 1, 15, "N");
        parse(head[1], 1, 1000000000000000000L, "T");
        if (!lines[1].matches("[0-9]+( [0-9]+)*")) {
            throw new IllegalArgumentException("Вторая строка должна содержать числа через пробел: \""
                    + lines[1] + "\"");
        }
        String[] tokens = lines[1].split(" ");
        if (tokens.length != n) {
            throw new IllegalArgumentException("Ожидалось " + n + " чисел p_i, получилось " + tokens.length);
        }
        for (int i = 0; i < tokens.length; i++) {
            parse(tokens[i], 1, 1000000000L, "p_" + (i + 1));
        }
    }

    private static long parse(String token, long min, long max, String name) {
        if (token.length() > 1 && token.charAt(0) == '0') {
            throw new IllegalArgumentException(name + " с ведущим нулём: " + token);
        }
        if (token.length() > 19) {
            throw new IllegalArgumentException(name + " слишком длинное: " + token);
        }
        long value = Long.parseLong(token);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " = " + value + " вне диапазона [" + min + ", " + max + "]");
        }
        return value;
    }
}
