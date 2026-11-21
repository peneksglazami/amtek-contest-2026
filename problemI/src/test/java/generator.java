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
 * Генератор тестов задачи "J - Лазертаг роботов". Запуск из каталога problemJ.
 * <p>
 * Тесты (вход -&gt; ответ):
 * <pre>
 * 01  пример 1: конец стены лежит на луче 1-4, обход за 2 передачи -&gt; 5 2
 * 02  пример 2: стен нет, луч сквозь другого робота, напрямую -&gt; 3 1
 * 03  пример 3: стена лежит на луче (коллинеарное перекрытие) -&gt; 2 2
 * 04  N=2, M=0, минимальный вход -&gt; 1 1
 * 05  стена-точка на отрезке -&gt; 0 -1
 * 06  стена-точка рядом с отрезком, не на нём -&gt; 1 1
 * 07  параллельные отрезки без пересечения -&gt; 1 1
 * 08  коллинеарные отрезки с зазором, без перекрытия -&gt; 1 1
 * 09  диагональное коллинеарное перекрытие -&gt; 0 -1
 * 10  обычное трансверсальное пересечение -&gt; 0 -1
 * 11  луч проходит в зазор между двумя стенами -&gt; 1 1
 * 12  тот же луч, но концы стен закрывают точку прохода -&gt; 0 -1
 * 13  параллельные отрезки, ограничивающие прямоугольники пересекаются -&gt; 1 1
 * 14  стена разделяет поле, граф несвязен -&gt; 2 -1
 * 15  роботы 1 и N видят друг друга (ответ 1), другие пары закрыты -&gt; 4 1
 * 16  коллинеарное перекрытие, концы стены заданы в обратном порядке -&gt; 0 -1
 * 17  вертикальное коллинеарное перекрытие -&gt; 0 -1
 * 18  змейка из 5 роботов, путь длины 4 -&gt; 4 4
 * 19  луч сквозь другого робота, соседняя пара закрыта стеной -&gt; 5 1
 * 20  координаты ровно +/-10000, стен нет -&gt; 1 1
 * 21  координаты +/-10000, конец стены — середина диагонали -&gt; 0 -1
 * 22  координаты +/-10000, стена проходит в одной единице от диагонали -&gt; 1 1
 * 23  N=100, M=0, все пары видят друг друга -&gt; 4950 1
 * 24  змейка N=100, M=98, только соседние рёбра -&gt; 99 99
 * 25  N=100, M=100, стены параллельны лучам и не пересекают их -&gt; 4950 1
 * 26  N=100, M=100, случайное поле на максимальных координатах
 * 27  N=2, M=100, блокирует только последняя стена-точка -&gt; 0 -1
 * 28-30  случайные маленькие поля, сверены с перебором
 * </pre>
 * После записи тестов гоняется стресс: не меньше 1000 случайных маленьких входов,
 * эталон сверяется с перебором. Стресс не пишет файлы в репозиторий.
 */
public class generator {

    private static final List<String> inputs = new ArrayList<String>();
    private static final List<String> expected = new ArrayList<String>();

    public static void main(String[] args) throws IOException {
        add("4 1\n0 0\n0 3\n4 3\n4 0\n2 0 2 1", "5 2");
        add("3 0\n0 0\n5 0\n10 0", "3 1");
        add("3 1\n0 0\n3 4\n6 0\n2 0 4 0", "2 2");
        add("2 0\n0 0\n0 1", "1 1");
        add("2 1\n0 0\n4 4\n2 2 2 2", "0 -1");
        add("2 1\n0 0\n4 0\n2 1 2 1", "1 1");
        add("2 1\n0 0\n5 0\n0 1 5 1", "1 1");
        add("2 1\n0 0\n3 0\n5 0 8 0", "1 1");
        add("2 1\n0 0\n6 6\n2 2 4 4", "0 -1");
        add("2 1\n0 0\n4 2\n2 -1 2 3", "0 -1");
        add("2 2\n0 0\n4 2\n2 -5 2 0\n2 2 2 5", "1 1");
        add("2 2\n0 0\n4 2\n2 -5 2 1\n2 1 2 5", "0 -1");
        add("2 1\n0 0\n2 2\n0 1 2 3", "1 1");
        add("4 1\n0 0\n0 2\n6 0\n6 2\n3 -1 3 3", "2 -1");
        add("4 1\n0 0\n0 2\n0 4\n5 0\n0 3 0 3", "4 1");
        add("2 1\n0 0\n6 0\n4 0 1 0", "0 -1");
        add("2 1\n0 0\n0 6\n0 4 0 2", "0 -1");
        add(snake(5), "4 4");
        add("4 1\n0 0\n2 0\n4 0\n2 3\n2 1 2 2", "5 1");
        add("2 0\n-10000 -10000\n10000 10000", "1 1");
        add("2 1\n-10000 -10000\n10000 10000\n0 0 0 1", "0 -1");
        add("2 1\n-10000 -10000\n10000 10000\n0 1 0 10000", "1 1");
        add(lineOfRobots(), "4950 1");
        add(snake(100), "99 99");
        add(parallelWalls(), "4950 1");

        Random rnd = new Random(20261121L);
        add(randomField(rnd, 100, 100, 10000), null);
        add(decoyPoints(), "0 -1");
        add(randomField(rnd, 5, 4, 15), null);
        add(randomField(rnd, 7, 6, 40), null);
        add(randomField(rnd, 8, 8, 50), null);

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

        stress();
    }

    /**
     * Роботы (i, i^2) на строго выпуклой цепочке. Вертикальная стена x = k
     * от y = k^2+1 до y = 10000 пересекает каждую хорду, перепрыгивающую через k,
     * и не задевает рёбра между соседями. Граф видимости — путь, ответ (N-1) (N-1).
     */
    private static String snake(int n) {
        StringBuilder sb = new StringBuilder();
        sb.append(n).append(' ').append(n - 2);
        for (int i = 0; i < n; i++) {
            sb.append('\n').append(i).append(' ').append(i * i);
        }
        for (int k = 1; k <= n - 2; k++) {
            sb.append('\n').append(k).append(' ').append(k * k + 1);
            sb.append(' ').append(k).append(' ').append(10000);
        }
        return sb.toString();
    }

    private static String lineOfRobots() {
        StringBuilder sb = new StringBuilder();
        sb.append("100 0");
        for (int i = 0; i < 100; i++) {
            sb.append('\n').append(i).append(" 0");
        }
        return sb.toString();
    }

    private static String parallelWalls() {
        StringBuilder sb = new StringBuilder();
        sb.append("100 100");
        for (int i = 0; i < 100; i++) {
            sb.append('\n').append(-5000 + 100 * i).append(" 0");
        }
        for (int k = 0; k < 100; k++) {
            sb.append("\n-10000 ").append(200 + k).append(" 10000 ").append(200 + k);
        }
        return sb.toString();
    }

    private static String decoyPoints() {
        StringBuilder sb = new StringBuilder();
        sb.append("2 100\n0 0\n10 0");
        for (int i = 0; i < 99; i++) {
            int x = i - 50;
            sb.append('\n').append(x).append(" 3 ").append(x).append(" 3");
        }
        sb.append("\n5 0 5 0");
        return sb.toString();
    }

    private static String randomField(Random rnd, int n, int m, int limit) {
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            int guard = 0;
            while (true) {
                if (++guard > 100000) {
                    throw new IllegalStateException("не удалось разместить роботов");
                }
                xs[i] = rnd.nextInt(2 * limit + 1) - limit;
                ys[i] = rnd.nextInt(2 * limit + 1) - limit;
                boolean duplicate = false;
                for (int j = 0; j < i; j++) {
                    if (xs[i] == xs[j] && ys[i] == ys[j]) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    break;
                }
            }
        }
        int[][] walls = new int[m][4];
        for (int k = 0; k < m; k++) {
            int guard = 0;
            while (true) {
                if (++guard > 100000) {
                    throw new IllegalStateException("не удалось разместить стену");
                }
                for (int t = 0; t < 4; t++) {
                    walls[k][t] = rnd.nextInt(2 * limit + 1) - limit;
                }
                if (!hitsRobot(xs, ys, walls[k])) {
                    break;
                }
            }
        }
        return format(xs, ys, walls);
    }

    private static String format(int[] xs, int[] ys, int[][] walls) {
        StringBuilder sb = new StringBuilder();
        sb.append(xs.length).append(' ').append(walls.length);
        for (int i = 0; i < xs.length; i++) {
            sb.append('\n').append(xs[i]).append(' ').append(ys[i]);
        }
        for (int k = 0; k < walls.length; k++) {
            sb.append('\n').append(walls[k][0]).append(' ').append(walls[k][1]);
            sb.append(' ').append(walls[k][2]).append(' ').append(walls[k][3]);
        }
        return sb.toString();
    }

    private static boolean hitsRobot(int[] xs, int[] ys, int[] wall) {
        for (int i = 0; i < xs.length; i++) {
            if (pointOnSegment(xs[i], ys[i], wall[0], wall[1], wall[2], wall[3])) {
                return true;
            }
        }
        return false;
    }

    private static void add(String input, String answer) {
        inputs.add(input.replace("\n", "\r\n"));
        expected.add(answer);
    }

    private static void stress() {
        Random rnd = new Random(20260321L);
        int randomSmall = 0;
        while (randomSmall < 1000) {
            int n = 2 + rnd.nextInt(7);
            int m = rnd.nextInt(9);
            compare(randomField(rnd, n, m, 30));
            randomSmall++;
        }
        for (int i = 0; i < 200; i++) {
            compare(structured(rnd, i));
        }
        for (int i = 0; i < 200; i++) {
            int n = 2 + rnd.nextInt(4);
            int m = rnd.nextInt(6);
            compare(randomField(rnd, n, m, 10000));
        }
        System.out.println("Стресс: 1000 случайных маленьких, 200 специальных, 200 с координатами до 10000 — совпало");
    }

    /**
     * Заранее устроенные маленькие входы: коллинеарное перекрытие и зазор,
     * касание конца стены, промах на одну единицу, параллельная стена.
     */
    private static String structured(Random rnd, int index) {
        int y = rnd.nextInt(41) - 20;
        int x = rnd.nextInt(21) - 30;
        int mode = index % 5;
        if (mode == 0) {
            return two(x, y, x + 8, y, x + 2, y, x + 5, y);
        }
        if (mode == 1) {
            return two(x, y, x + 8, y, x + 10, y, x + 12, y);
        }
        if (mode == 2) {
            return two(x, y, x + 6, y, x + 3, y, x + 3, y + 4);
        }
        if (mode == 3) {
            return two(x, y, x + 6, y, x + 3, y + 1, x + 3, y + 5);
        }
        int x0 = rnd.nextInt(15) - 20;
        int y0 = rnd.nextInt(15) - 20;
        return two(x0, y0, x0 + 6, y0 + 6, x0 + 2, y0 + 2, x0 + 4, y0 + 4);
    }

    private static String two(int ax, int ay, int bx, int by, int cx, int cy, int dx, int dy) {
        int[] coords = {ax, ay, bx, by, cx, cy, dx, dy};
        for (int coord : coords) {
            if (coord < -10000 || coord > 10000) {
                throw new IllegalStateException("координата стресса вне диапазона: " + coord);
            }
        }
        if (ax == bx && ay == by) {
            throw new IllegalStateException("совпавшие роботы в стрессе");
        }
        if (pointOnSegment(ax, ay, cx, cy, dx, dy) || pointOnSegment(bx, by, cx, cy, dx, dy)) {
            throw new IllegalStateException("робот на стене в стрессе");
        }
        return "2 1\n" + ax + " " + ay + "\n" + bx + " " + by + "\n"
                + cx + " " + cy + " " + dx + " " + dy;
    }

    private static void compare(String input) {
        String text = input.replace("\r\n", "\n").replace("\n", "\r\n");
        validator.validate(text);
        String answer = run(text, false);
        String bruteAnswer = run(text, true);
        if (!answer.equals(bruteAnswer)) {
            throw new IllegalStateException("стресс: эталон " + answer + ", перебор " + bruteAnswer
                    + "\n" + text);
        }
    }

    private static boolean pointOnSegment(long px, long py, long ax, long ay, long bx, long by) {
        if (cross(bx - ax, by - ay, px - ax, py - ay) != 0) {
            return false;
        }
        return overlap(px, px, ax, bx) && overlap(py, py, ay, by);
    }

    private static long cross(long ax, long ay, long bx, long by) {
        return ax * by - ay * bx;
    }

    private static boolean overlap(long a, long b, long c, long d) {
        if (a > b) {
            long t = a;
            a = b;
            b = t;
        }
        if (c > d) {
            long t = c;
            c = d;
            d = t;
        }
        return Math.max(a, c) <= Math.min(b, d);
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
