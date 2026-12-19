public class validator {
    static void validate(String input) {
        if (!input.matches("[1-9][0-9]{0,6} [1-9][0-9]{0,6}")) {
            throw new IllegalArgumentException("Ожидаются два натуральных числа");
        }
        for (String token : input.split(" ")) {
            if (Integer.parseInt(token) > 1_000_000) {
                throw new IllegalArgumentException("Число больше миллиона");
            }
        }
    }
}
