/**
 * Валидатор входа задачи "A - Дубайский шоколад".
 * <p>
 * Формат: одна строка "N M K" — три целых числа через один пробел, без ведущих нулей,
 * 1 &lt;= N, M &lt;= 10^6, 1 &lt;= K &lt;= 10^12. Допускается только перевод строки CRLF в конце.
 */
public class validator {

    static void validate(String input) {
        String text = input;
        if (text.endsWith("\r\n")) {
            text = text.substring(0, text.length() - 2);
        }
        if (!text.matches("[0-9]+ [0-9]+ [0-9]+")) {
            throw new IllegalArgumentException("Ожидалась одна строка из трёх целых чисел через пробел: \""
                    + input + "\"");
        }
        String[] tokens = text.split(" ");
        parse(tokens[0], 1, 1000000L, "N");
        parse(tokens[1], 1, 1000000L, "M");
        parse(tokens[2], 1, 1000000000000L, "K");
    }

    private static long parse(String token, long min, long max, String name) {
        if (token.length() > 1 && token.charAt(0) == '0') {
            throw new IllegalArgumentException(name + " с ведущим нулём: " + token);
        }
        if (token.length() > 13) {
            throw new IllegalArgumentException(name + " слишком длинное: " + token);
        }
        long value = Long.parseLong(token);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " = " + value + " вне диапазона [" + min + ", " + max + "]");
        }
        return value;
    }
}
