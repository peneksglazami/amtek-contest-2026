import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.Scanner;

/**
 * 01–02: примеры. 03–06: пустой список, подарок себе, обмен вдвоём.
 * 07–12: повтор дарителя, все четыре пары для двух участников, лишние и пропущенные записи,
 * независимые циклы и подарок себе при различных получателях.
 * 13–17: случайные перестановки и списки пар, сверенные с перебором.
 * 18–21: максимальное число участников и записей.
 */
public class generator {
    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        tests.add(pack(3, "2 3", "1 2", "3 1"));
        tests.add(pack(3, "1 2", "2 1", "3 2"));
        tests.add(pack(1));
        tests.add(pack(1, "1 1"));
        tests.add(pack(2, "1 2", "2 1"));
        tests.add(pack(2));
        tests.add(pack(3, "1 2", "1 3", "2 1"));
        tests.add(pack(2, "1 1", "1 2", "2 1", "2 2"));
        tests.add(pack(3, "1 2", "2 1", "1 3", "3 1"));
        tests.add(pack(3, "1 2", "2 3"));
        tests.add(pack(4, "4 3", "1 2", "3 4", "2 1"));
        tests.add(pack(3, "1 1", "2 3", "3 2"));

        Random random = new Random(20261203L);
        for (int n = 5; n <= 7; n++) {
            tests.add(cycle(n, random, false));
        }
        tests.add(randomPairs(8, random));
        tests.add(randomPairs(20, random));

        int smallTests = tests.size();
        tests.add(cycle(20000, random, false));
        tests.add(cycle(20000, random, true));
        tests.add(pack(20000));
        tests.add(densePairs(142, 20000));
        String[] largeAnswers = {"YES", "NO", "NO", "NO"};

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

    private static String pack(int n, String... pairs) {
        StringBuilder input = new StringBuilder().append(n).append(' ').append(pairs.length);
        for (String pair : pairs) {
            input.append("\r\n").append(pair);
        }
        return input.toString();
    }

    private static String cycle(int n, Random random, boolean duplicateRecipient) {
        List<Integer> order = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);
        String[] pairs = new String[n];
        for (int i = 0; i < n; i++) {
            int recipient = order.get((i + 1) % n);
            if (duplicateRecipient && i == n - 1) {
                recipient = order.get(1);
            }
            pairs[i] = order.get(i) + " " + recipient;
        }
        return pack(n, pairs);
    }

    private static String randomPairs(int n, Random random) {
        Set<String> pairs = new LinkedHashSet<>();
        while (pairs.size() < n) {
            int giver = 1 + random.nextInt(n);
            int recipient = 1 + (giver + random.nextInt(n - 1)) % n;
            pairs.add(giver + " " + recipient);
        }
        return pack(n, pairs.toArray(new String[0]));
    }

    private static String densePairs(int n, int count) {
        String[] pairs = new String[count];
        for (int i = 0; i < count; i++) {
            pairs[i] = (1 + i / n) + " " + (1 + i % n);
        }
        return pack(n, pairs);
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
