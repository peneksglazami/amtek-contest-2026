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
 * 01–03 примеры, 04–12 границы, деление нацело и с остатком, 13–20 случайные пары.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        String[] cases = {"23 5", "12 4", "3 10", "1 1", "1 1000000", "1000000 1",
                "1000000 1000000", "999999 1000000", "1000000 999999", "17 9", "1000000 3", "999999 9"};
        for (String input : cases) {
            tests.add(input);
        }
        Random rnd = new Random(20261218L);
        for (int i = 0; i < 8; i++) {
            tests.add((1 + rnd.nextInt(1000000)) + " " + (1 + rnd.nextInt(1000)));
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
