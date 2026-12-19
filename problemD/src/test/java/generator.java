import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 01–03 примеры, 04–14 малые числа, пропуски и кратные 42.
 * 15–17 соседи кратного 42, 18–21 случайные числа, 22–28 граница и все остатки по модулю 6.
 */
public class generator {

    private static final long MAX_N = 1_000_000L;
    private static final long BRUTE_LIMIT = 10_000_000L;
    private static final File DIR = new File("src/test/resources");

    public static void main(String[] args) throws IOException {
        Random rnd = new Random(20261121L);
        List<Long> tests = new ArrayList<>();
        tests.add(67L);
        tests.add(42L);
        tests.add(29L);
        tests.add(1L);
        tests.add(5L);
        tests.add(6L);
        tests.add(7L);
        tests.add(11L);
        tests.add(13L);
        tests.add(23L);
        tests.add(30L);
        tests.add(35L);
        tests.add(71L);
        tests.add(84L);
        tests.add(4199L);
        tests.add(4200L);
        tests.add(4201L);
        tests.add(randomBetween(rnd, 1_000L, 1_000_000L));
        tests.add(randomBetween(rnd, 100L, 999L));
        tests.add(randomBetween(rnd, 10_000L, 99_999L));
        tests.add(randomBetween(rnd, MAX_N / 10, MAX_N));
        for (long k = 5; k >= 0; k--) {
            tests.add(MAX_N - k);
        }
        tests.add(MAX_N / 42 * 42);

        if (!DIR.isDirectory() && !DIR.mkdirs()) {
            throw new IOException("Не удалось создать каталог " + DIR);
        }
        File[] old = DIR.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f);
                }
            }
        }

        for (int i = 0; i < tests.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = Long.toString(tests.get(i));
            try {
                validator.validate(input);
            } catch (RuntimeException e) {
                throw new IllegalStateException("Тест " + name + " некорректен: " + e.getMessage(), e);
            }
            String answer = run(input, false);
            if (tests.get(i) <= BRUTE_LIMIT) {
                String expected = run(input, true);
                if (!expected.equals(answer)) {
                    throw new IllegalStateException("Тест " + name + ": solver выдал \"" + answer
                            + "\", brute выдал \"" + expected + "\"");
                }
            }
            write(new File(DIR, name), input);
            write(new File(DIR, name + ".a"), answer);
        }
        System.out.println("Записано тестов: " + tests.size());
    }

    private static long randomBetween(Random rnd, long lo, long hi) {
        return lo + (rnd.nextLong() >>> 1) % (hi - lo + 1);
    }

    private static String run(String input, boolean useBrute) throws UnsupportedEncodingException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, "US-ASCII");
        try (Scanner in = new Scanner(input)) {
            if (useBrute) {
                brute.solve(in, out);
            } else {
                solver.solve(in, out);
            }
        }
        out.flush();
        String result = new String(bytes.toByteArray(), StandardCharsets.US_ASCII);
        result = result.replace("\r\n", "\n");
        while (result.endsWith("\n")) {
            result = result.substring(0, result.length() - 1);
        }
        return result.replace("\n", "\r\n");
    }

    private static void write(File file, String content) throws IOException {
        Files.write(file.toPath(), content.getBytes(StandardCharsets.US_ASCII));
    }
}
