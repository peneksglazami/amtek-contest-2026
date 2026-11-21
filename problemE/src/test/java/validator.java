/**
 * Валидатор входа задачи "E - Ровер-доставщик".
 * <p>
 * Формат: первая строка — S (1..100000 символов из F, L, R), вторая — K (1..10^9, без ведущих нулей).
 * Строки разделены CRLF, лишних пробелов, строк и перевода строки в конце нет.
 */
public class validator {

    static final int MAX_LEN = 100000;
    static final long MAX_K = 1000000000L;

    static void validate(String input) {
        String[] lines = input.split("\r\n", -1);
        if (lines.length != 2) {
            throw new IllegalArgumentException("ожидается ровно 2 строки, разделённые CRLF, найдено " + lines.length);
        }
        String s = lines[0];
        if (s.isEmpty() || s.length() > MAX_LEN) {
            throw new IllegalArgumentException("длина S вне диапазона [1, " + MAX_LEN + "]: " + s.length());
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != 'F' && c != 'L' && c != 'R') {
                throw new IllegalArgumentException("недопустимый символ в S в позиции " + (i + 1) + ": код " + (int) c);
            }
        }
        String ks = lines[1];
        if (!ks.matches("[1-9][0-9]{0,9}")) {
            throw new IllegalArgumentException("K не является положительным целым без ведущих нулей: '" + ks + "'");
        }
        long k = Long.parseLong(ks);
        if (k < 1 || k > MAX_K) {
            throw new IllegalArgumentException("K вне диапазона [1, " + MAX_K + "]: " + k);
        }
    }
}
