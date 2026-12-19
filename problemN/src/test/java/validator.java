/**
 * Строгая проверка входа задачи "N - Коллаж".
 * Размеры, строки таблицы, число команд и запись каждой команды должны совпасть с условием.
 */
public class validator {

    private static final int MAX_SIDE = 200;
    private static final int MAX_Q = 200;
    private static final long MAX_K = 1000000000L;

    static void validate(String input) {
        if (input.isEmpty() || input.endsWith("\n")) {
            throw new IllegalArgumentException("Вход пуст или заканчивается переводом строки");
        }
        String[] lines = splitLines(input);
        if (lines.length < 4) {
            throw new IllegalArgumentException("Слишком мало строк: " + lines.length);
        }
        String[] size = oneSpace(lines[0], "Первая строка");
        if (size.length != 2) {
            throw new IllegalArgumentException("В первой строке ожидаются h и w");
        }
        int h = positive(size[0], "h", MAX_SIDE);
        int w = positive(size[1], "w", MAX_SIDE);
        int rowEnd = 1 + h;
        if (lines.length <= rowEnd) {
            throw new IllegalArgumentException("Не хватает строк таблицы");
        }
        for (int r = 0; r < h; r++) {
            String row = lines[1 + r];
            if (row.length() != w || !row.matches("[a-z]+")) {
                throw new IllegalArgumentException("Строка " + (r + 1) + " должна содержать ровно " + w
                        + " строчных латинских букв");
            }
        }
        int q = positive(lines[rowEnd], "q", MAX_Q);
        if (lines.length != rowEnd + 1 + q) {
            throw new IllegalArgumentException("Ожидалось " + q + " команд, строк после q: "
                    + (lines.length - rowEnd - 1));
        }
        for (int i = 0; i < q; i++) {
            checkCommand(lines[rowEnd + 1 + i], i + 1);
        }
    }

    private static String[] splitLines(String input) {
        if (input.contains("\r\n")) {
            if (input.replace("\r\n", "").indexOf('\n') >= 0) {
                throw new IllegalArgumentException("Смешанные переводы строк");
            }
            return input.split("\r\n", -1);
        }
        return input.split("\n", -1);
    }

    private static void checkCommand(String line, int index) {
        if (line.equals("R") || line.equals("F") || line.equals("S") || line.equals("T")) {
            return;
        }
        if (line.length() >= 3 && (line.charAt(0) == 'X' || line.charAt(0) == 'Y') && line.charAt(1) == ' ') {
            String number = line.substring(2);
            if (number.matches("0|[1-9][0-9]{0,9}")) {
                long k = Long.parseLong(number);
                if (k <= MAX_K) {
                    return;
                }
            }
        }
        throw new IllegalArgumentException("Некорректная команда " + index + ": \"" + line + "\"");
    }

    private static String[] oneSpace(String line, String what) {
        if (line.indexOf("  ") >= 0 || line.startsWith(" ") || line.endsWith(" ")) {
            throw new IllegalArgumentException(what + ": лишние пробелы");
        }
        return line.split(" ");
    }

    private static int positive(String token, String name, int max) {
        if (!token.matches("[1-9][0-9]{0,2}")) {
            throw new IllegalArgumentException(name + " записано неверно: " + token);
        }
        int value = Integer.parseInt(token);
        if (value > max) {
            throw new IllegalArgumentException(name + " = " + value + " больше " + max);
        }
        return value;
    }
}
