import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

/**
 * 01–03 примеры. 04–08 одна ёлка, граница круга, диагональ квадрата и крайние координаты.
 * 09–15 лучший номер в конце, равные максимумы, оси и точка сразу за границей.
 * 16–20 случайные поля. 21–25 по 500 ёлок, включая полное покрытие и изолированные точки.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        tests.add(field(5, "0 0", "3 4", "6 0", "3 8", "12 0"));
        tests.add(field(2, "0 0", "10 0", "20 0"));
        tests.add(field(10, "0 0", "0 5", "5 0", "5 5"));
        tests.add(field(1, "-10000 10000"));
        tests.add(field(1, "0 0", "1 0"));
        tests.add(field(1, "0 0", "1 1"));
        tests.add(field(10000, "-10000 -10000", "10000 10000"));
        tests.add(field(10000, "-6000 8000", "6000 -8000", "0 0"));
        tests.add(field(5, "3 4", "-3 -4", "-4 3", "4 -3", "0 0"));
        tests.add(field(2, "-10 -10", "0 0", "2 0", "4 0", "6 0"));
        tests.add(field(1, "7 8", "7 10", "7 9"));
        tests.add(field(5, "-4 -5", "-4 0", "-4 5", "1 0", "-9 0"));
        tests.add(field(10000, "0 0", "10000 1", "10000 0"));
        tests.add(field(5, "0 0", "5 5", "0 5", "5 0"));
        tests.add(field(3, "0 0", "50 50", "51 50", "1 0", "2 0", "52 50", "53 50"));

        Random rnd = new Random(20261218L);
        for (int i = 1; i <= 5; i++) {
            tests.add(randomField(rnd, 7 * i, 3 * i, 20));
        }
        tests.add(randomField(rnd, 500, 10000, 10000));
        tests.add(randomField(rnd, 500, 900, 10000));
        tests.add(randomField(rnd, 500, 10000, 100));
        String[] row = new String[500];
        for (int i = 0; i < row.length; i++) {
            row[i] = (2 * i - 500) + " 0";
        }
        tests.add(field(1, row));
        tests.add(field(498, row));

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

    private static String field(int r, String... trees) {
        return trees.length + " " + r + "\r\n" + String.join("\r\n", trees);
    }

    private static String randomField(Random rnd, int n, int r, int limit) {
        Set<String> seen = new HashSet<>();
        String[] trees = new String[n];
        for (int i = 0; i < n; i++) {
            do {
                int x = rnd.nextInt(2 * limit + 1) - limit;
                int y = rnd.nextInt(2 * limit + 1) - limit;
                trees[i] = x + " " + y;
            } while (!seen.add(trees[i]));
        }
        return field(r, trees);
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
