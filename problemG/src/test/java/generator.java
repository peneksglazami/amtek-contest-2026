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
 * Генератор тестов задачи "G - Рилсы на перемене". Запуск из каталога problemG.
 * <p>
 * Тесты (вход -> ответ):
 * <pre>
 * 01  пример 1: N=5, T=10 -> 12          жадные «смотреть подряд» и «по f/d» ошибаются, без свайпов было бы 15
 * 02  пример 2: N=4, T=7 -> 3            лучший ролик недостижим из-за трёх свайпов перед ним (без свайпов 102)
 * 03  N=1, T=1, d=1 -> 5                 минимальный вход, ролик заканчивается ровно в момент звонка
 * 04  N=1, T=1, d=2 -> 0                 единственный ролик не помещается
 * 05  N=1, T=10^4, d=10^4 -> 10^6        d = T, максимальные d и f
 * 06  N=1, T=10, d=3 -> 7                ответ не достигается при времени ровно T; ролик нельзя смотреть дважды
 * 07  3 ролика, T=10 -> 10               жадность по f/d (берёт третий ролик) даёт 7
 * 08  4 ролика, T=10 -> 14               жадность «досматривать, пока влезает» досматривает длинный первый и даёт 1
 * 09  N=5, T=3 -> 9                      смотреть остаток ленты не обязательно (пролистать всё не хватит времени)
 * 10  N=1000, T=10^4, все f=0 -> 0
 * 11  N=1000, T=10^4, все d=10^4 -> f_1  досмотреть можно только первый ролик (без свайпов — максимум f)
 * 12  N=1000, T=500, все d=1 -> сумма f первых 500
 * 13  N=1000, T=10^4, d=10, f=10^6 -> 10^9   максимальный ответ
 * 14  N=1000, T=10^4: 990 «пустых» роликов, затем 10 роликов по 1000 с -> 9*10^6 (без свайпов 10^7)
 * 15  N=1000, T=10^4: 600 длинных скучных роликов, затем 400 коротких — свайпы съедают 600 с
 * 16  N=1000, T=10^4: сначала 50 средних скучных роликов, потом короткие весёлые — против «смотреть подряд»
 * 17  N=1000, T=10^4: f почти пропорционально d — против жадности по f/d
 * 18  N=1000, T=1200, d от 1 до 10 — пролистать всю ленту до конца невыгодно
 * 19  N=1000, T=10^4, случайные d до 10^4 и f до 10^6
 * 20  N=1000, T=10^4, случайные d до 30
 * 21  N=1000, T=7000, случайные d до 10^4 — многие ролики длиннее перемены
 * 22  N=1000, T=10^4, все f=10^6, d до 20 — максимум числа досмотренных роликов
 * 23  N=1000, T=10^4, случайные d до 100, f до 10^6
 * 24-28  случайные маленькие тесты (N до 16), сверены с перебором
 * </pre>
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
        add("1 10000\n10000 1000000", "1000000");
        add("1 10\n3 7", "7");
        add("3 10\n5 5\n5 5\n6 7", "10");
        add("4 10\n10 1\n3 5\n3 5\n2 4", "14");
        add("5 3\n3 9\n1 0\n1 0\n1 0\n1 0", "9");

        Random rnd = new Random(20261121L);
        int n = 1000;
        int[] d = new int[n];
        int[] f = new int[n];

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(10000);
            f[i] = 0;
        }
        add(build(10000, d, f), "0");

        for (int i = 0; i < n; i++) {
            d[i] = 10000;
            f[i] = 500000 + rnd.nextInt(500001);
        }
        f[0] = 1234;
        add(build(10000, d, f), "1234");

        long sum = 0;
        for (int i = 0; i < n; i++) {
            d[i] = 1;
            f[i] = rnd.nextInt(1000001);
            if (i < 500) {
                sum += f[i];
            }
        }
        add(build(500, d, f), String.valueOf(sum));

        for (int i = 0; i < n; i++) {
            d[i] = 10;
            f[i] = 1000000;
        }
        add(build(10000, d, f), "1000000000");

        for (int i = 0; i < n; i++) {
            d[i] = i < 990 ? 10000 : 1000;
            f[i] = i < 990 ? 0 : 1000000;
        }
        add(build(10000, d, f), "9000000");

        for (int i = 0; i < n; i++) {
            if (i < 600) {
                d[i] = 5000 + rnd.nextInt(5001);
                f[i] = rnd.nextInt(101);
            } else {
                d[i] = 1 + rnd.nextInt(60);
                f[i] = rnd.nextInt(1000001);
            }
        }
        add(build(10000, d, f), null);

        for (int i = 0; i < n; i++) {
            if (i < 50) {
                d[i] = 150 + rnd.nextInt(101);
                f[i] = rnd.nextInt(1000);
            } else {
                d[i] = 1 + rnd.nextInt(20);
                f[i] = 500000 + rnd.nextInt(500001);
            }
        }
        add(build(10000, d, f), null);

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(100);
            f[i] = d[i] * 1000 + rnd.nextInt(100);
        }
        add(build(10000, d, f), null);

        randomFill(rnd, d, f, 10, 1000000);
        add(build(1200, d, f), null);

        randomFill(rnd, d, f, 10000, 1000000);
        add(build(10000, d, f), null);

        randomFill(rnd, d, f, 30, 1000000);
        add(build(10000, d, f), null);

        randomFill(rnd, d, f, 10000, 1000000);
        add(build(7000, d, f), null);

        for (int i = 0; i < n; i++) {
            d[i] = 1 + rnd.nextInt(20);
            f[i] = 1000000;
        }
        add(build(10000, d, f), null);

        randomFill(rnd, d, f, 100, 1000000);
        add(build(10000, d, f), null);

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
