/**
 * Валидатор входа задачи "G - Рилсы на перемене".
 * <p>
 * Формат: первая строка "N T", затем ровно N строк "d f"; числа целые, через один пробел,
 * без ведущих нулей, строки разделены CRLF (допускается один CRLF в конце файла).
 * 1 &lt;= N &lt;= 1000, 1 &lt;= T &lt;= 10^4, 1 &lt;= d &lt;= 10^4, 0 &lt;= f &lt;= 10^6.
 */
public class validator {

    static void validate(String input) {
        String text = input;
        if (text.endsWith("\r\n")) {
            text = text.substring(0, text.length() - 2);
        }
        if (text.replace("\r\n", "").indexOf('\r') >= 0 || text.replace("\r\n", "").indexOf('\n') >= 0) {
            throw new IllegalArgumentException("Строки должны разделяться CRLF");
        }
        String[] lines = text.split("\r\n", -1);
        String[] first = splitPair(lines[0], 1);
        long n = parse(first[0], 1, 1000, "N");
        parse(first[1], 1, 10000, "T");
        if (lines.length != n + 1) {
            throw new IllegalArgumentException("Ожидалось " + (n + 1) + " строк, получено " + lines.length);
        }
        for (int i = 1; i <= n; i++) {
            String[] pair = splitPair(lines[i], i + 1);
            parse(pair[0], 1, 10000, "d[" + i + "]");
            parse(pair[1], 0, 1000000, "f[" + i + "]");
        }
    }

    private static String[] splitPair(String line, int lineNo) {
        if (!line.matches("[0-9]+ [0-9]+")) {
            throw new IllegalArgumentException("Строка " + lineNo + ": ожидались два целых числа через пробел: \""
                    + line + "\"");
        }
        return line.split(" ");
    }

    private static long parse(String token, long min, long max, String name) {
        if (token.length() > 1 && token.charAt(0) == '0') {
            throw new IllegalArgumentException(name + " с ведущим нулём: " + token);
        }
        if (token.length() > 8) {
            throw new IllegalArgumentException(name + " слишком длинное: " + token);
        }
        long value = Long.parseLong(token);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " = " + value + " вне диапазона [" + min + ", " + max + "]");
        }
        return value;
    }
}
