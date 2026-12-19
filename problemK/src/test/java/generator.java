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
 * 01–02 примеры, 03–09 один ролик, точное время, свайпы, досрочная остановка.
 * 10–14 предельные наборы с известным ответом. 15–23 случайные ленты из 200 роликов.
 * 24–28 короткие случайные ленты с полным перебором.
 */
public class generator {

    private static final int BRUTE_LIMIT = 18;

    private static final List<String> inputs = new ArrayList<>();
    private static final List<String> expected = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        add("5 10\n6 4\n2 3\n3 5\n1 1\n4 6", "12");
        add("4 7\n1 1\n1 1\n1 1\n5 100", "3");
        add("1 1\n1 5", "5");
        add("1 1\n2 1000000", "0");
        add("1 1000\n1000 1000000", "1000000");
        add("1 10\n3 7", "7");
        add("3 10\n5 5\n5 5\n6 7", "10");
        add("4 10\n10 1\n3 5\n3 5\n2 4", "14");
        add("5 3\n3 9\n1 0\n1 0\n1 0\n1 0", "9");

        Random rnd = new Random(20261121L);
        int n = 200;
        int[] d = new int[n];
        int[] f = new int[n];

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(10000);
            f[i] = 0;
        }
        add(build(1000, d, f), "0");

        for (int i = 0; i < n; i++) {
            d[i] = 1000;
            f[i] = 500000 + rnd.nextInt(500001);
        }
        f[0] = 1234;
        add(build(1000, d, f), "1234");

        long sum = 0;
        for (int i = 0; i < n; i++) {
            d[i] = 1;
            f[i] = rnd.nextInt(1000001);
            if (i < 100) {
                sum += f[i];
            }
        }
        add(build(100, d, f), String.valueOf(sum));

        for (int i = 0; i < n; i++) {
            d[i] = 5;
            f[i] = 1000000;
        }
        add(build(1000, d, f), "200000000");

        for (int i = 0; i < n; i++) {
            d[i] = i < 190 ? 10000 : 100;
            f[i] = i < 190 ? 0 : 1000000;
        }
        add(build(1000, d, f), "8000000");

        for (int i = 0; i < n; i++) {
            if (i < 120) {
                d[i] = 5000 + rnd.nextInt(5001);
                f[i] = rnd.nextInt(101);
            } else {
                d[i] = 1 + rnd.nextInt(60);
                f[i] = rnd.nextInt(1000001);
            }
        }
        add(build(1000, d, f), null);

        for (int i = 0; i < n; i++) {
            if (i < 50) {
                d[i] = 150 + rnd.nextInt(101);
                f[i] = rnd.nextInt(1000);
            } else {
                d[i] = 1 + rnd.nextInt(20);
                f[i] = 500000 + rnd.nextInt(500001);
            }
        }
        add(build(1000, d, f), null);

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(100);
            f[i] = d[i] * 1000 + rnd.nextInt(100);
        }
        add(build(1000, d, f), null);

        randomFill(rnd, d, f, 10, 1000000);
        add(build(240, d, f), null);

        randomFill(rnd, d, f, 10000, 1000000);
        add(build(1000, d, f), null);

        randomFill(rnd, d, f, 30, 1000000);
        add(build(1000, d, f), null);

        randomFill(rnd, d, f, 10000, 1000000);
        add(build(700, d, f), null);

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(20);
            f[i] = 1000000;
        }
        add(build(1000, d, f), null);

        randomFill(rnd, d, f, 100, 1000000);
        add(build(1000, d, f), null);

        int[][] small = {{8, 20, 8, 20}, {12, 40, 12, 100}, {14, 30, 6, 10}, {15, 60, 20, 1000000}, {16, 25, 4, 9}};
        for (int[] p : small) {
            int sn = p[0];
            int[] sd = new int[sn];
            int[] sf = new int[sn];
            randomFill(rnd, sd, sf, p[2], p[3]);
            add(build(p[1], sd, sf), null);
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir);
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File file : old) {
                if (file.isFile() && !file.delete()) {
                    throw new IOException("Не удалось удалить " + file);
                }
            }
        }

        for (int i = 0; i < inputs.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = inputs.get(i);
            validator.validate(input);

            String answer = run(input, false);
            if (expected.get(i) != null && !answer.equals(expected.get(i))) {
                throw new IllegalStateException("Тест " + name + ": эталон выдал " + answer
                        + ", ожидалось " + expected.get(i));
            }
            if (new Scanner(input).nextInt() <= BRUTE_LIMIT) {
                String bruteAnswer = run(input, true);
                if (!answer.equals(bruteAnswer)) {
                    throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", перебор " + bruteAnswer);
                }
            }

            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            System.out.println(name + ": " + input.substring(0, input.indexOf('\r') < 0 ? input.length()
                    : input.indexOf('\r')) + " -> " + answer);
        }
    }

    private static void randomFill(Random rnd, int[] d, int[] f, int maxD, int maxF) {
        for (int i = 0; i < d.length; i++) {
            d[i] = 1 + rnd.nextInt(maxD);
            f[i] = rnd.nextInt(maxF + 1);
        }
    }

    private static String build(int total, int[] d, int[] f) {
        StringBuilder sb = new StringBuilder();
        sb.append(d.length).append(' ').append(total);
        for (int i = 0; i < d.length; i++) {
            sb.append('\n').append(d[i]).append(' ').append(f[i]);
        }
        return sb.toString();
    }

    private static void add(String input, String answer) {
        inputs.add(input.replace("\n", "\r\n"));
        expected.add(answer);
    }

    private static String run(String input, boolean useBrute) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        Scanner in = new Scanner(input);
        if (useBrute) {
            brute.solve(in, out);
        } else {
            solver.solve(in, out);
        }
        out.flush();
        return new String(bytes.toByteArray(), StandardCharsets.US_ASCII);
    }
}
