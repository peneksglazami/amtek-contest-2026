public class validator {
    static void validate(String input) {
        if (!input.matches("[01]{1,1000}")) {
            throw new IllegalArgumentException("Требуется от 1 до 1000 нулей и единиц");
        }
    }
}
