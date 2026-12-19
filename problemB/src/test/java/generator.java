import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

/**
 * 01–03 примеры, 04–12 один день, равные серии, максимум в начале, конце и середине.
 * 13–16 максимальная длина, 17–20 случайные последовательности.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        String[] cases = {"0111011011", "00000", "1111", "0", "1", "011", "110", "10101",
                "11011", "111001011", "10001111", "0001000"};
        for (String input : cases) {
            tests.add(input);
        }
        tests.add(repeat('0', 1000));
        tests.add(repeat('1', 1000));
        tests.add(repeat('1', 500) + "0" + repeat('1', 499));
        tests.add("0" + repeat('1', 999));
        Random rnd = new Random(20261218L);
        for (int p = 1; p <= 4; p++) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 250 * p; i++) {
                s.append(rnd.nextInt(5) < p ? '1' : '0');
            }
            tests.add(s.toString());
        }

        Path directory = Files.createDirectories(Paths.get("src/test/resources"));
        for (int i = 0; i < tests.size(); i++) {
            String name = String.format(Locale.ROOT, "%02d", i + 1);
            String input = tests.get(i);
            validator.validate(input);
            String answer = solve(input, false);
            String expected = solve(input, true);
            if (!answer.equals(expected)) {
                throw new IllegalStateException("Тест " + name + ": ожидалось " + expected + ", получено " + answer);
            }
            Files.write(directory.resolve(name), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(directory.resolve(name + ".a"), answer.getBytes(StandardCharsets.US_ASCII));
        }
    }

    private static String repeat(char c, int n) {
        char[] s = new char[n];
        java.util.Arrays.fill(s, c);
        return new String(s);
    }

    private static String solve(String input, boolean useBrute) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner in = new Scanner(input); PrintStream out = new PrintStream(buffer)) {
            if (useBrute) {
                brute.solve(in, out);
            } else {
                solver.solve(in, out);
            }
        }
        return new String(buffer.toByteArray(), StandardCharsets.US_ASCII).trim();
    }
}
