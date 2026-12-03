import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class validator {
    private static final Pattern PAIR = Pattern.compile("(?:0|[1-9][0-9]{0,4}) (?:0|[1-9][0-9]{0,4})");

    static void validate(String input) {
        String[] lines = input.split("\\r?\\n", -1);
        int[] size = readPair(lines[0]);
        int n = size[0];
        int m = size[1];
        if (n < 1 || n > 20000 || m > 20000 || lines.length != m + 1) {
            throw new IllegalArgumentException("Некорректное число участников или записей");
        }
        Set<String> pairs = new HashSet<>();
        for (int i = 1; i <= m; i++) {
            int[] pair = readPair(lines[i]);
            if (pair[0] < 1 || pair[0] > n || pair[1] < 1 || pair[1] > n) {
                throw new IllegalArgumentException("Номер участника вне диапазона в строке " + (i + 1));
            }
            if (!pairs.add(lines[i])) {
                throw new IllegalArgumentException("Повтор пары в строке " + (i + 1) + ": " + lines[i]);
            }
        }
    }

    private static int[] readPair(String line) {
        if (!PAIR.matcher(line).matches()) {
            throw new IllegalArgumentException("Ожидалась строка из двух целых чисел: " + line);
        }
        int space = line.indexOf(' ');
        return new int[]{Integer.parseInt(line.substring(0, space)), Integer.parseInt(line.substring(space + 1))};
    }
}
