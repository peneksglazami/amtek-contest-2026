import java.util.regex.Pattern;

public class validator {
    private static final Pattern SIZE = Pattern.compile("[1-9][0-9]{0,3}");
    private static final Pattern BOX = Pattern.compile("[1-9][0-9]{0,9}( [1-9][0-9]{0,9}){2}");

    static void validate(String input) {
        String[] lines = input.split("\\r?\\n", -1);
        if (!SIZE.matcher(lines[0]).matches()) {
            throw new IllegalArgumentException("Ожидалось количество коробок");
        }
        int n = Integer.parseInt(lines[0]);
        if (n > 1000 || lines.length != n + 1) {
            throw new IllegalArgumentException("Некорректное количество коробок");
        }
        for (int i = 1; i <= n; i++) {
            if (!BOX.matcher(lines[i]).matches()) {
                throw new IllegalArgumentException("Ожидались три размера коробки в строке " + (i + 1));
            }
            for (String token : lines[i].split(" ")) {
                if (Long.parseLong(token) > 1000000000L) {
                    throw new IllegalArgumentException("Размер коробки вне диапазона в строке " + (i + 1));
                }
            }
        }
    }
}
