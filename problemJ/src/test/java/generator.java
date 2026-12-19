import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 01–03 примеры, 04–07 отсутствие знаков, минимальная длина и ведущий ноль.
 * 08–14 длинные серии нулей и девятизначные числа, 15–18 отрицательные суммы и знаки.
 * 19–24 случайные строки с гарантированным решением.
 */
public class generator {

    private static final String[] MANUAL = {
            "20261",
            "20270",
            "2010017",
            "2027",
            "20",
            "2026",
            "02027",
            "000002027",
            "200000027",
            "202700000",
            "999999999",
            "000000000",
            "271828182",
            "199912026",
            "210003025",
            "333102023",
            "1120252",
            "016002020",
    };

    private static final int[] RANDOM_LENGTHS = {5, 6, 8, 9, 7, 9};

    public static void main(String[] args) throws IOException {
        List<String> tests = new ArrayList<>();
        for (String s : MANUAL) {
            tests.add(s);
        }
        Random r = new Random(20270101L);
        for (int len : RANDOM_LENGTHS) {
            String s = makeReachable(r, len);
            while (tests.contains(s)) {
                s = makeReachable(r, len);
            }
            tests.add(s);
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir.getAbsolutePath());
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.getName().matches("[0-9]{2}(\\.a)?") && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f.getAbsolutePath());
                }
            }
        }

        for (int i = 0; i < tests.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = tests.get(i);
            validator.validate(input);
            String answer = run(true, input);
            String expected = run(false, input);
            if (!answer.equals(expected)) {
                throw new IllegalStateException("Тест " + name + " (" + input + "): solver = " + answer
                        + ", brute = " + expected);
            }
            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            System.out.println(name + ": " + input + " -> " + answer);
        }
    }

    /**
     * Строка из len (от 5 до 9) цифр, у которой есть хотя бы одна расстановка со значением 2027:
     * случайное начало со случайными знаками, а последнее число подбирается так, чтобы сумма стала 2027.
     */
    static String makeReachable(Random r, int len) {
        while (true) {
            int last = Math.min(len - 1, 3 + r.nextInt(len - 3));
            int p = len - last;
            StringBuilder s = new StringBuilder();
            long sum = 0;
            int sign = 1;
            long cur = 0;
            for (int i = 0; i < p; i++) {
                int digit = r.nextInt(10);
                s.append(digit);
                int op = i == 0 ? 0 : r.nextInt(3);
                if (op == 0) {
                    cur = cur * 10 + digit;
                } else {
                    sum += sign * cur;
                    sign = op == 1 ? 1 : -1;
                    cur = digit;
                }
            }
            sum += sign * cur;
            long v = Math.abs(2027 - sum);
            String tail = Long.toString(v);
            if (tail.length() > last) {
                continue;
            }
            while (tail.length() < last) {
                tail = "0" + tail;
            }
            return s + tail;
        }
    }

    static String run(boolean reference, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        Scanner in = new Scanner(input);
        if (reference) {
            solver.solve(in, out);
        } else {
            brute.solve(in, out);
        }
        out.flush();
        return bytes.toString();
    }
}
