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
 * 01–02 примеры, 03–10 единичная длина, запрет склейки, избыток отрезков, разные остатки.
 * 11–18 случайные малые наборы с перебором. 19–25 большие длины, K и переполнение счётчика.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        tests.add("4 11\r\n802 743 457 539");
        tests.add("2 6\r\n2 3");
        tests.add("1 1\r\n1");
        tests.add("1 2\r\n1");
        tests.add("1 3\r\n10");
        tests.add("2 3\r\n5 4");
        tests.add("3 2\r\n7 7 7");
        tests.add("4 10\r\n1 2 3 4");
        tests.add("5 1\r\n4 7 100 15 2");
        tests.add("3 7\r\n8 12 8");
        Random rnd = new Random(20261218L);
        for (int n = 3; n <= 10; n++) {
            StringBuilder line = new StringBuilder(n + " " + (1 + rnd.nextInt(20 * n)) + "\r\n");
            for (int i = 0; i < n; i++) {
                if (i > 0) {
                    line.append(' ');
                }
                line.append(1 + rnd.nextInt(200));
            }
            tests.add(line.toString());
        }
        int smallTests = tests.size();
        tests.add("1 1\r\n1000000000");
        tests.add("1 1000000000\r\n1000000000");
        tests.add("3 2\r\n999999999 1000000000 1");
        tests.add("2 3\r\n1000000000 1000000000");
        tests.add("10000 1000000000\r\n" + copies("1000000000"));
        tests.add("10000 1000000000\r\n" + copies("1"));
        tests.add("10000 1\r\n" + copies("1000000000"));
        String[] largeAnswers = {"1000000000", "1", "999999999", "500000000", "10000", "0", "1000000000"};

        Path directory = Files.createDirectories(Paths.get("src/test/resources"));
        for (int i = 0; i < tests.size(); i++) {
            String name = String.format(Locale.ROOT, "%02d", i + 1);
            String input = tests.get(i);
            validator.validate(input);
            String answer = solve(input, false);
            String expected = i < smallTests ? solve(input, true) : largeAnswers[i - smallTests];
            if (!answer.equals(expected)) {
                throw new IllegalStateException("Тест " + name + ": ожидалось " + expected + ", получено " + answer);
            }
            Files.write(directory.resolve(name), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(directory.resolve(name + ".a"), answer.getBytes(StandardCharsets.US_ASCII));
        }
    }

    private static String copies(String value) {
        return String.join(" ", java.util.Collections.nCopies(10000, value));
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
