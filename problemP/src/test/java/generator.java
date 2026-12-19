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
 * 01–03 примеры. 04–10 прямые лучи, продолжения стен, разрыв, две компоненты.
 * 11–13 границы координат. 14–16 цепочки и полный граф.
 * 17–30 случайные поля, в том числе максимальные. Все ответы проверяет алгоритм Флойда.
 */
public class generator {

    private static final List<String> inputs = new ArrayList<String>();
    private static final List<String> expected = new ArrayList<String>();

    public static void main(String[] args) throws IOException {
        add("4 1\n0 0\n0 3\n4 3\n4 0\n2 -1 2 1", "5 2");
        add("3 0\n0 0\n5 1\n10 0", "3 1");
        add("2 1\n0 0\n4 0\n2 -1 2 1", "0 -1");
        add("2 0\n0 0\n0 1", "1 1");
        add("2 1\n0 0\n4 4\n2 3 3 4", "1 1");
        add("2 1\n0 0\n4 0\n2 1 2 5", "1 1");
        add("2 1\n0 0\n5 0\n6 -1 6 1", "1 1");
        add("2 1\n0 0\n4 2\n2 -1 2 3", "0 -1");
        add("2 2\n0 0\n4 2\n2 -5 2 0\n3 2 3 5", "1 1");
        add("4 1\n0 0\n0 2\n6 0\n6 2\n3 -1 3 3", "2 -1");
        add("2 0\n-10000 -10000\n10000 10000", "1 1");
        add("2 1\n-10000 -10000\n10000 10000\n-10000 10000 10000 -10000", "0 -1");
        add("2 1\n-10000 -10000\n10000 10000\n0 1 0 10000", "1 1");

        Random rnd = new Random(20261121L);
        add(chain(rnd, 5), "4 4");
        add(chain(rnd, 50), "49 49");
        add(randomField(rnd, 50, 0, 10000), "1225 1");
        for (int i = 0; i < 7; i++) {
            add(randomField(rnd, 5 + 2 * i, i + 1, 100), null);
            add(randomField(rnd, 50, i == 6 ? 50 : 2 + 5 * i, 10000), null);
        }

        if (inputs.size() != 30) {
            throw new IllegalStateException("ожидалось ровно 30 тестов, получилось " + inputs.size());
        }

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("не удалось создать " + dir);
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File file : old) {
                if (file.isFile() && !file.delete()) {
                    throw new IOException("не удалось удалить " + file);
                }
            }
        }

        for (int i = 0; i < inputs.size(); i++) {
            String name = String.format("%02d", i + 1);
            String input = inputs.get(i);
            validator.validate(input);
            String answer = run(input, false);
            if (expected.get(i) != null && !answer.equals(expected.get(i))) {
                throw new IllegalStateException("тест " + name + ": эталон выдал " + answer
                        + ", ожидалось " + expected.get(i));
            }
            String bruteAnswer = run(input, true);
            if (!answer.equals(bruteAnswer)) {
                throw new IllegalStateException("тест " + name + ": эталон " + answer + ", перебор " + bruteAnswer);
            }
            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            String first = input.substring(0, input.indexOf('\r'));
            System.out.println(name + ": " + first + " -> " + answer);
        }

        for (int i = 0; i < 1000; i++) {
            String input = randomField(rnd, 2 + rnd.nextInt(7), rnd.nextInt(9), 50).replace("\n", "\r\n");
            validator.validate(input);
            if (!run(input, false).equals(run(input, true))) {
                throw new IllegalStateException("Несовпадение на поле\n" + input);
            }
        }
    }

    // Хорда между соседями проходит ниже стены. Хорда, пропускающая
    // вершину i, проходит над параболой на высоте хотя бы 4*(1-0.15^2).
    private static String chain(Random rnd, int n) {
        int[] xs = new int[3 * n - 4], ys = new int[xs.length];
        for (int i = 0; i < n; i++) {
            xs[i] = 100 * i;
            ys[i] = 4 * i * i;
        }
        int pos = n;
        for (int i = 1; i < n - 1; i++) {
            for (int attempt = 0; ; attempt++) {
                if (attempt == 10000) {
                    throw new IllegalStateException("Не удалось построить стену " + i);
                }
                int shift = 1 + rnd.nextInt(15);
                int x = xs[i] + shift;
                int y = ys[i] + (8 * i + 4) * shift / 100 + 1 + rnd.nextInt(3);
                if (!validator.canAdd(xs, ys, pos, x, y)) {
                    continue;
                }
                xs[pos] = x;
                ys[pos] = y;
                int top = 9700 + rnd.nextInt(301);
                if (validator.canAdd(xs, ys, pos + 1, x, top)) {
                    xs[pos + 1] = x;
                    ys[pos + 1] = top;
                    pos += 2;
                    break;
                }
            }
        }
        return format(n, xs, ys);
    }

    private static String randomField(Random rnd, int n, int m, int limit) {
        int[] xs = new int[n + 2 * m], ys = new int[xs.length];
        for (int i = 0; i < xs.length; i++) {
            do {
                xs[i] = rnd.nextInt(2 * limit + 1) - limit;
                ys[i] = rnd.nextInt(2 * limit + 1) - limit;
            } while (!validator.canAdd(xs, ys, i, xs[i], ys[i]));
        }
        return format(n, xs, ys);
    }

    private static String format(int n, int[] xs, int[] ys) {
        StringBuilder sb = new StringBuilder(n + " " + (xs.length - n) / 2);
        for (int i = 0; i < xs.length; i++) {
            sb.append(i < n || (i - n) % 2 == 0 ? '\n' : ' ').append(xs[i]).append(' ').append(ys[i]);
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
