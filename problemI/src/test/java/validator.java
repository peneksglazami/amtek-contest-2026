public class validator {
    static void validate(String input) {
        String[] lines = input.split("\r\n", -1);
        if (lines.length != 2) {
            throw new IllegalArgumentException("Ожидаются две строки");
        }
        String[] first = lines[0].split(" ", -1);
        String[] lengths = lines[1].split(" ", -1);
        if (first.length != 2 || number(first[0]) > 10000 || number(first[0]) != lengths.length) {
            throw new IllegalArgumentException("Некорректное число лент");
        }
        number(first[1]);
        for (String length : lengths) {
            number(length);
        }
    }

    private static int number(String s) {
        if (!s.matches("[1-9][0-9]{0,9}") || Long.parseLong(s) > 1_000_000_000L) {
            throw new IllegalArgumentException("Недопустимое число " + s);
        }
        return Integer.parseInt(s);
    }
}
