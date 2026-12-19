import java.util.HashSet;
import java.util.Set;

public class validator {
    static void validate(String input) {
        String[] lines = input.split("\r\n", -1);
        String[] header = lines[0].split(" ", -1);
        if (header.length != 2) {
            throw new IllegalArgumentException("Ожидались N и R");
        }
        int n = number(header[0], 1, 500);
        number(header[1], 1, 10000);
        if (lines.length != n + 1) {
            throw new IllegalArgumentException("Ожидалось пар координат: " + n);
        }
        Set<String> seen = new HashSet<>();
        for (int i = 1; i <= n; i++) {
            String[] xy = lines[i].split(" ", -1);
            if (xy.length != 2) {
                throw new IllegalArgumentException("Неверный формат координат ёлки " + i);
            }
            number(xy[0], -10000, 10000);
            number(xy[1], -10000, 10000);
            if (!seen.add(lines[i])) {
                throw new IllegalArgumentException("Повтор координат ёлки " + i);
            }
        }
    }

    private static int number(String token, int min, int max) {
        if (!token.matches("0|-?[1-9][0-9]{0,4}")) {
            throw new IllegalArgumentException("Неверная запись числа " + token);
        }
        int value = Integer.parseInt(token);
        if (value < min || value > max) {
            throw new IllegalArgumentException("Число вне диапазона: " + token);
        }
        return value;
    }
}
