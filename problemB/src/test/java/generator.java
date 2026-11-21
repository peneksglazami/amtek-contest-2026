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
 * Генератор тестов задачи "B - Six-Seven". Запуск из каталога problemB.
 * <pre>
 * 01  67 - пример 1: два способа, минимум при наибольшем числе семёрок
 * 02  42 - пример 2: 7 шестёрок или 6 семёрок (ловит выбор минимума "наоборот")
 * 03  29 - пример 3: наибольшее непредставимое число (число Фробениуса для 6 и 7)
 * 04  1 - минимальное N, способов нет
 * 05  5 - "дыра" 1..5
 * 06  6 - одна шестёрка (одно слагаемое)
 * 07  7 - одна семёрка (одно слагаемое)
 * 08  11 - "дыра" 8..11
 * 09  13 - 6 + 7
 * 10  23 - "дыра": N mod 6 = 5, но 7 * 5 > N
 * 11  30 - первое число сплошного ряда представимых (только шестёрки)
 * 12  35 - ровно пять семёрок: N mod 6 = 5 и 7 * 5 = N
 * 13  71 - наибольшее N с единственным способом
 * 14  84 - N = 2 * 42, три способа, минимум - одни семёрки
 * 15  2147483647 - N = максимум int
 * 16  2147483648 - N = максимум int + 1
 * 17  42 * 2^31 - количество способов больше максимума int
 * 18  случайное N из [10^3, 10^6] (сверено с перебором)
 * 19  случайное N из [10^6, 10^7] (сверено с перебором)
 * 20  случайное N из [10^11, 10^13]
 * 21  случайное N из [10^17, 10^18]
 * 22  10^18 - 5, N mod 6 = 5
 * 23  10^18 - 4, N mod 6 = 0
 * 24  10^18 - 3, N mod 6 = 1
 * 25  10^18 - 2, N mod 6 = 2
 * 26  10^18 - 1, N mod 6 = 3
 * 27  10^18 - максимальное N, N mod 6 = 4
 * 28  наибольшее кратное 42 не больше 10^18
 * </pre>
 */
public class generator {

    private static final long MAX_N = 1_000_000_000_000_000_000L;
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
        tests.add((long) Integer.MAX_VALUE);
        tests.add((long) Integer.MAX_VALUE + 1);
        tests.add(42L * (1L << 31));
        tests.add(randomBetween(rnd, 1_000L, 1_000_000L));
        tests.add(randomBetween(rnd, 1_000_000L, 10_000_000L));
        tests.add(randomBetween(rnd, 100_000_000_000L, 10_000_000_000_000L));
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
