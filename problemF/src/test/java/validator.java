/**
 * Валидатор входа задачи "F - Лабубомат".
 * <p>
 * Формат: одна строка S из строчных латинских букв, 1 &lt;= |S| &lt;= 2*10^5.
 * Допускается только перевод строки CRLF в конце.
 */
public class validator {

    static final int MAX_N = 200000;

    static void validate(String input) {
        String text = input;
        if (text.endsWith("\r\n")) {
            text = text.substring(0, text.length() - 2);
        }
        int n = text.length();
        if (n < 1 || n > MAX_N) {
            throw new IllegalArgumentException("Длина строки " + n + " вне диапазона [1, " + MAX_N + "]");
        }
        for (int i = 0; i < n; i++) {
            char ch = text.charAt(i);
            if (ch < 'a' || ch > 'z') {
                throw new IllegalArgumentException("Недопустимый символ с кодом " + (int) ch
                        + " в позиции " + (i + 1) + ": ожидались только строчные латинские буквы");
            }
        }
    }
}
