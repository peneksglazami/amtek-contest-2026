/**
 * Проверка входного файла задачи "C - Сделай 2027": ровно одна строка из 2..10 цифр.
 * Допускается только один перевод строки в конце файла.
 */
public class validator {

    static void validate(String input) {
        String s = input;
        if (s.endsWith("\r\n")) {
            s = s.substring(0, s.length() - 2);
        } else if (s.endsWith("\n")) {
            s = s.substring(0, s.length() - 1);
        }
        if (s.length() < 2 || s.length() > 10) {
            throw new IllegalArgumentException("Длина строки должна быть от 2 до 10, получено " + s.length()
                    + ": \"" + input + "\"");
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Символ на позиции " + (i + 1) + " не цифра (код "
                        + (int) c + "): \"" + input + "\"");
            }
        }
    }
}
