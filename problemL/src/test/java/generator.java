import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

/**
 * 01–02: примеры. 03–08: минимальная и максимальная коробки,
 * одинаковые коробки, поворот, совпадение среднего и максимального размеров.
 * 09–13: большой диапазон размеров, несовместимые пропорции,
 * конкурирующие цепочки, одинаковые минимумы, повтор внутри цепочки.
 * 14–18: случайные наборы, сверенные с перебором.
 * 19–21: 1000 коробок, образующих цепочку, 1000 одинаковых коробок,
 * 500 пар одинаковых коробок.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        tests.add(pack("6 4 9", "1 5 2", "2 8 3", "1 7 7"));
        tests.add(pack("2 3 4", "2 5 6"));
        tests.add(pack("1 1 1"));
        tests.add(pack("1000000000 1000000000 1000000000"));
        tests.add(pack("4 3 2", "2 4 3", "3 2 4"));
        tests.add(pack("4 7 3", "6 2 3"));
        tests.add(pack("2 4 7", "3 4 8"));
        tests.add(pack("2 4 7", "3 5 7"));
        tests.add(pack("1000000000 1000000000 1000000000", "1 1 1",
                "999999999 999999999 999999999"));
        tests.add(pack("2 2 100", "10 10 10", "1 1 101"));
        tests.add(pack("1 2 2", "3 3 10", "1 1 8", "2 2 9"));
        tests.add(pack("3 4 5", "3 6 7", "3 8 9", "4 7 8", "5 8 10"));
        tests.add(pack("4 5 6", "3 2 4", "2 4 3", "1 1 2"));

        Random random = new Random(20261203L);
        for (int n = 4; n <= 8; n++) {
            String[] boxes = new String[n];
            for (int i = 0; i < n; i++) {
                boxes[i] = (1 + random.nextInt(8)) + " " + (1 + random.nextInt(8))
                        + " " + (1 + random.nextInt(8));
            }
            tests.add(pack(boxes));
        }

        int smallTests = tests.size();
        tests.add(layered(1, random));
        tests.add(pack(Collections.nCopies(1000, "4 4 4").toArray(new String[0])));
        tests.add(layered(2, random));
        String[] largeAnswers = {"1000", "1", "500"};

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

    private static String pack(String... boxes) {
        return boxes.length + "\r\n" + String.join("\r\n", boxes);
    }

    private static String layered(int copies, Random random) {
        List<String> boxes = new ArrayList<>();
        for (int i = 1; i <= 1000 / copies; i++) {
            for (int j = 0; j < copies; j++) {
                boxes.add((2000 + i) + " " + i + " " + (1000 + i));
            }
        }
        Collections.shuffle(boxes, random);
        return pack(boxes.toArray(new String[0]));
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
