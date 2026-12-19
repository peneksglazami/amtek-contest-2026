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
 * Генератор тестов задачи "M - Змейка". Запуск из каталога problemM.
 * <p>
 * Каждый тест строится моделированием игры (класс {@link Game}): очередное яблоко выбирается
 * в момент его появления среди свободных клеток, поэтому гарантия условия соблюдается.
 * Яблоки, которые в игре так и не появятся (игра закончилась раньше), могут стоять где угодно.
 * <pre>
 * 01 — пример 1: поле 1x4, разворот змейки длины 2, затем удар о левый край (ответ 2 3)
 * 02 — пример 2: голова въезжает в клетку уходящего хвоста, затем змейка длины 5 разворачивается и врезается в себя
 * 03 — пример 3: второе яблоко лежит в клетке, через которую голова прошла до его появления; змейка выжила
 * 04 — минимум: поле 1x1, яблок нет, один ход — сразу за край
 * 05 — поле 1000x1000, старт в правом нижнем углу, первый же ход в стену; A = Q = 100000
 * 06 — змейка длины 2 разворачивается туда-обратно 99999 раз и выживает; последующие яблоки лежат на её клетках
 * 07 — змейка длины 3 долго (50000 ходов) гуляет и врезается в себя при развороте
 * 08 — полоса 1x1000: много разворотов длины 2, затем съедено яблоко и разворот длины 3 — авария
 * 09 — яблоки закончились: змейка длины 1001 40 раз обходит гамильтонов цикл поля 50x50 по клеткам бывших яблок
 * 10 — цикл по полю 100x100, яблоки в случайных свободных клетках; голова многократно проходит клетки будущих яблок
 * 11 — змейка на всё поле 2x2 гоняется за своим хвостом 99997 ходов
 * 12 — змейка на всё поле 316x316 (длина 99856), затем гоняется за хвостом; A = 99855, Q = 100000
 * 13 — змейка на всё поле 250x399, на последнем (100000-м) ходу разворот — авария
 * 14 — максимум: поле 1000x1000, яблоко на каждом ходу, итоговая длина 100001 (список тела не успевает)
 * 15 — максимум: змейка длины 50001 идёт змейкой по полю 1000x1000, на 100000-м ходу поворачивает в своё тело
 * 16 — максимум: «нейросеть» (жадный случайный игрок) на поле 1000x1000, яблоки рядом с головой
 * 17 — вертикальная полоса 1000x1: съедено 499 яблок, удар о нижний край на 1000-м ходу (путаница строк и столбцов)
 * 18 — поле 3x1000, жадный случайный игрок
 * 19 — яблок нет, змейка длины 1 случайно блуждает со сносом вправо и врезается в правый край
 * 20 — 26 — маленькие случайные игры (сверены с перебором)
 * </pre>
 */
public class generator {

    static final String DIR = "src/test/resources";
    static final String DIRS = "UDLR";
    static final int MAX = 100000;

    static int testNo = 0;

    public static void main(String[] args) throws IOException {
        File dir = new File(DIR);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir.getAbsolutePath());
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f);
                }
            }
        }

        // 01-03: примеры из условия
        emit(lines("1 4 1 1", "1", "1 2", "RLL"), "2 3");
        emit(lines("2 3 1 1", "4", "1 2", "2 2", "2 1", "1 3", "RDLURRLD"), "5 7");
        emit(lines("1 5 1 1", "2", "1 5", "1 2", "RRRRLLL"), "3 0");

        // 04: минимум
        emit(lines("1 1 1 1", "0", "D"), "1 1");

        // 05: первый ход в стену, максимальный объём входа
        {
            Random rnd = new Random(5);
            Game g = new Game(1000, 1000, 999, 999, MAX);
            g.setFeeder(1, gg -> gg.cell(rnd.nextInt(999), rnd.nextInt(1000)));
            g.move('R');
            padRandom(g, rnd, MAX);
            fillExtra(g, rnd, MAX);
            emit(g, "1 1");
        }

        // 06: разворот змейки длины 2 разрешён
        {
            Random rnd = new Random(6);
            Game g = new Game(1000, 1000, 499, 499, MAX);
            g.setFeeder(2, gg -> gg.appleCnt == 0 ? gg.cell(499, 500) : gg.cell(0, 0));
            g.move('R');
            while (g.moves.length() < MAX) {
                g.move(g.moves.length() % 2 == 1 ? 'L' : 'R');
            }
            g.finish();
            for (int i = 0; i < 300; i++) {
                g.addExtra(g.cell(499, 499 + rnd.nextInt(2)));
            }
            fillExtra(g, rnd, 1000);
            emit(g, "2 0");
        }

        // 07: разворот змейки длины 3 — авария после долгой прогулки
        {
            Random rnd = new Random(7);
            Game g = new Game(1000, 1000, 499, 499, MAX);
            g.setFeeder(2, gg -> gg.appleCnt == 0 ? gg.cell(499, 500) : gg.cell(499, 501));
            g.move('R');
            g.move('R');
            for (int i = 0; i < 50000; i++) {
                g.move(g.choose(rnd, 0, 0));
            }
            g.move(opposite(g.moves.charAt(g.moves.length() - 1)));
            padRandom(g, rnd, MAX);
            g.finish();
            emit(g, "3 50003");
        }

        // 08: полоса 1x1000, развороты длины 2, потом рост и разворот длины 3
        {
            Random rnd = new Random(8);
            Game g = new Game(1, 1000, 0, 0, 5000);
            g.setFeeder(2, gg -> gg.appleCnt == 0 ? gg.cell(0, 1) : gg.cell(0, 3));
            g.move('R');
            for (int i = 0; i < 1000; i++) {
                g.move('L');
                g.move('R');
            }
            g.move('R');
            g.move('R');
            g.move('L');
            padRandom(g, rnd, 5000);
            g.finish();
            emit(g, "3 2004");
        }

        // 09: яблоки закончились, голова ходит по клеткам бывших яблок
        {
            int[] cyc = cycle(50, 50);
            Game g = new Game(50, 50, cyc[0] / 50, cyc[0] % 50, MAX);
            g.setFeeder(1000, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX);
            g.finish();
            emit(g, "1001 0");
        }

        // 10: клетки будущих яблок посещаются до их появления
        {
            Random rnd = new Random(10);
            int[] cyc = cycle(100, 100);
            Game g = new Game(100, 100, cyc[0] / 100, cyc[0] % 100, MAX);
            g.setFeeder(1000, gg -> gg.randomFreeCell(rnd, 0, 0));
            followCycle(g, cyc, MAX);
            g.finish();
            fillExtra(g, rnd, 1000);
            emit(g, null);
        }

        // 11: всё поле 2x2, погоня за хвостом
        {
            int[] cyc = cycle(2, 2);
            Game g = new Game(2, 2, 0, 0, MAX);
            g.setFeeder(3, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX);
            g.finish();
            emit(g, "4 0");
        }

        // 12: всё поле 316x316
        {
            int[] cyc = cycle(316, 316);
            Game g = new Game(316, 316, 0, 0, MAX);
            g.setFeeder(cyc.length - 1, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX);
            g.finish();
            emit(g, "99856 0");
        }

        // 13: всё поле 250x399, разворот на последнем ходу
        {
            int[] cyc = cycle(250, 399);
            Game g = new Game(250, 399, 0, 0, MAX);
            g.setFeeder(cyc.length - 1, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX - 1);
            g.move(opposite(g.moves.charAt(g.moves.length() - 1)));
            g.finish();
            emit(g, "99750 100000");
        }

        // 14: яблоко на каждом ходу, длина 100001
        {
            int[] cyc = cycle(1000, 1000);
            Game g = new Game(1000, 1000, 0, 0, MAX);
            g.setFeeder(MAX, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX);
            g.finish();
            emit(g, "100001 0");
        }

        // 15: длина 50001, поворот в собственное тело на последнем ходу
        {
            int[] cyc = cycle(1000, 1000);
            Game g = new Game(1000, 1000, 0, 0, MAX);
            g.setFeeder(50000, gg -> cyc[gg.appleCnt + 1]);
            followCycle(g, cyc, MAX - 1);
            g.move('U');
            g.finish();
            emit(g, "50001 100000");
        }

        // 16: жадный случайный игрок на большом поле
        {
            Random rnd = new Random(16);
            Game g = ai(rnd, 1000, 1000, MAX, MAX, 0.3, 30, 0.95, 0);
            emit(g, null);
        }

        // 17: вертикальная полоса 1000x1
        {
            Random rnd = new Random(17);
            Game g = new Game(1000, 1, 0, 0, 2000);
            g.setFeeder(499, gg -> gg.cell(gg.appleCnt + 1, 0));
            while (g.alive) {
                g.move('D');
            }
            padRandom(g, rnd, 2000);
            g.finish();
            emit(g, "500 1000");
        }

        // 18: поле 3x1000
        {
            Random rnd = new Random(18);
            Game g = ai(rnd, 3, 1000, 20000, MAX, 0.7, 5, 0.8, 0);
            emit(g, null);
        }

        // 19: яблок нет, случайное блуждание до правого края
        {
            Random rnd = new Random(19);
            Game g = new Game(1000, 1000, 499, 499, MAX);
            g.setFeeder(0, gg -> -1);
            while (g.alive) {
                double x = rnd.nextDouble();
                g.move(x < 0.4 ? 'R' : x < 0.6 ? 'L' : x < 0.8 ? 'U' : 'D');
            }
            padRandom(g, rnd, MAX);
            g.finish();
            emit(g, null);
        }

        // 20-26: маленькие случайные игры
        {
            Random rnd = new Random(20);
            emit(ai(rnd, 1, 2, 5, 10, 1.0, 1, 0.9, 0.05), null);
            emit(ai(rnd, 2, 3, 10, 30, 1.0, 1, 0.9, 0.02), null);
            emit(ai(rnd, 3, 3, 20, 60, 0.8, 1, 0.8, 0.01), null);
            emit(ai(rnd, 4, 4, 30, 200, 0.5, 2, 0.7, 0), null);
            emit(ai(rnd, 5, 7, 40, 300, 0.5, 2, 0.9, 0.005), null);
            emit(ai(rnd, 8, 8, 100, 1000, 0.7, 3, 0.9, 0), null);
            emit(ai(rnd, 10, 10, 100, 2000, 0.6, 3, 0.95, 0), null);
        }
    }

    /** Модель игры, по ходу которой строится тест. Клетки нумеруются r * m + c (с нуля). */
    static final class Game {
        interface Feeder {
            /** Клетка очередного яблока (должна быть свободна) или -1, если яблок больше не будет. */
            int next(Game g);
        }

        final int n;
        final int m;
        final int startR;
        final int startC;
        final StringBuilder moves = new StringBuilder();
        int[] apples = new int[16];
        int appleCnt = 0;
        boolean closed = false;
        boolean finished = false;
        Feeder feeder;
        int appleLimit;

        final boolean[] busy;
        final int[] body;
        int tail = 0;
        int head = 0;
        int r;
        int c;
        int next = 0;
        boolean alive = true;
        int crashMove = 0;
        int crashLen = 0;
        long work = 0;

        Game(int n, int m, int r, int c, int maxQ) {
            this.n = n;
            this.m = m;
            this.startR = r;
            this.startC = c;
            this.r = r;
            this.c = c;
            busy = new boolean[n * m];
            body = new int[maxQ + 1];
            body[0] = cell(r, c);
            busy[body[0]] = true;
        }

        int cell(int rr, int cc) {
            return rr * m + cc;
        }

        int len() {
            return head - tail + 1;
        }

        void setFeeder(int limit, Feeder f) {
            appleLimit = limit;
            feeder = f;
            feed();
        }

        boolean needApple() {
            return alive && !closed && !finished && next == appleCnt;
        }

        int currentApple() {
            return alive && next < appleCnt ? apples[next] : -1;
        }

        private void feed() {
            if (!needApple()) {
                return;
            }
            int a = appleCnt < appleLimit ? feeder.next(this) : -1;
            if (a < 0) {
                closed = true;
                return;
            }
            if (busy[a]) {
                throw new IllegalStateException("яблоко появляется в клетке змейки");
            }
            push(a);
        }

        private void push(int a) {
            if (appleCnt == apples.length) {
                int[] t = new int[apples.length * 2];
                System.arraycopy(apples, 0, t, 0, appleCnt);
                apples = t;
            }
            apples[appleCnt++] = a;
        }

        void finish() {
            finished = true;
        }

        /** Игра окончена, а последнее яблоко списка так и не съедено — дальнейшие яблоки не появятся. */
        boolean canAddExtra() {
            return finished && !closed;
        }

        /** Яблоко, которое в игре никогда не появится; может стоять где угодно. */
        void addExtra(int a) {
            if (!canAddExtra()) {
                throw new IllegalStateException("дополнительное яблоко могло бы появиться");
            }
            push(a);
        }

        private int target(char d) {
            int nr = r + (d == 'D' ? 1 : d == 'U' ? -1 : 0);
            int nc = c + (d == 'R' ? 1 : d == 'L' ? -1 : 0);
            return nr < 0 || nr >= n || nc < 0 || nc >= m ? -1 : cell(nr, nc);
        }

        boolean safe(char d) {
            int t = target(d);
            return t >= 0 && (t == currentApple() || !busy[t] || t == body[tail]);
        }

        void move(char d) {
            if (finished || needApple()) {
                throw new IllegalStateException("ход в недопустимый момент");
            }
            moves.append(d);
            if (!alive) {
                return;
            }
            int lenBefore = len();
            work += lenBefore;
            int t = target(d);
            if (t < 0) {
                crash(lenBefore);
                return;
            }
            r = t / m;
            c = t % m;
            if (t == currentApple()) {
                next++;
            } else {
                busy[body[tail++]] = false;
            }
            if (busy[t]) {
                crash(lenBefore);
                return;
            }
            busy[t] = true;
            body[++head] = t;
            feed();
        }

        private void crash(int lenBefore) {
            alive = false;
            crashMove = moves.length();
            crashLen = lenBefore;
        }

        String answer() {
            return alive ? len() + " 0" : crashLen + " " + crashMove;
        }

        /** Ход «нейросети»: с вероятностью eps — любой, иначе безопасный, с вероятностью greedy — к яблоку. */
        char choose(Random rnd, double greedy, double eps) {
            List<Character> ok = new ArrayList<>();
            for (char d : DIRS.toCharArray()) {
                if (safe(d)) {
                    ok.add(d);
                }
            }
            if (ok.isEmpty() || rnd.nextDouble() < eps) {
                return DIRS.charAt(rnd.nextInt(4));
            }
            int a = currentApple();
            if (a >= 0 && rnd.nextDouble() < greedy) {
                int dist = Math.abs(r - a / m) + Math.abs(c - a % m);
                List<Character> closer = new ArrayList<>();
                for (char d : ok) {
                    int t = target(d);
                    if (Math.abs(t / m - a / m) + Math.abs(t % m - a % m) < dist) {
                        closer.add(d);
                    }
                }
                if (!closer.isEmpty()) {
                    return closer.get(rnd.nextInt(closer.size()));
                }
            }
            return ok.get(rnd.nextInt(ok.size()));
        }

        /** Свободная клетка: с вероятностью pNear — в квадрате радиуса radius вокруг головы; -1, если свободных нет. */
        int randomFreeCell(Random rnd, double pNear, int radius) {
            if (rnd.nextDouble() < pNear) {
                for (int i = 0; i < 50; i++) {
                    int rr = r + rnd.nextInt(2 * radius + 1) - radius;
                    int cc = c + rnd.nextInt(2 * radius + 1) - radius;
                    if (rr >= 0 && rr < n && cc >= 0 && cc < m && !busy[cell(rr, cc)]) {
                        return cell(rr, cc);
                    }
                }
            }
            for (int i = 0; i < 200; i++) {
                int a = rnd.nextInt(n * m);
                if (!busy[a]) {
                    return a;
                }
            }
            List<Integer> free = new ArrayList<>();
            for (int a = 0; a < n * m; a++) {
                if (!busy[a]) {
                    free.add(a);
                }
            }
            return free.isEmpty() ? -1 : free.get(rnd.nextInt(free.size()));
        }

        String build() {
            StringBuilder sb = new StringBuilder();
            sb.append(n).append(' ').append(m).append(' ').append(startR + 1).append(' ').append(startC + 1);
            sb.append("\r\n").append(appleCnt);
            for (int i = 0; i < appleCnt; i++) {
                sb.append("\r\n").append(apples[i] / m + 1).append(' ').append(apples[i] % m + 1);
            }
            sb.append("\r\n").append(moves);
            return sb.toString();
        }
    }

    /** Случайная игра «нейросети»: старт в случайной клетке, яблоки в свободных клетках. */
    static Game ai(Random rnd, int n, int m, int a, int q, double pNear, int radius, double greedy, double eps) {
        Game g = new Game(n, m, rnd.nextInt(n), rnd.nextInt(m), q);
        g.setFeeder(a, gg -> gg.randomFreeCell(rnd, pNear, radius));
        for (int i = 0; i < q; i++) {
            g.move(g.alive ? g.choose(rnd, greedy, eps) : DIRS.charAt(rnd.nextInt(4)));
        }
        g.finish();
        fillExtra(g, rnd, a);
        return g;
    }

    /** Гамильтонов цикл поля n x m (n чётно, m &gt;= 2), начинается в (0, 0). */
    static int[] cycle(int n, int m) {
        int[] res = new int[n * m];
        int k = 0;
        for (int c = 0; c < m; c++) {
            res[k++] = c;
        }
        for (int r = 1; r < n; r++) {
            if (r % 2 == 1) {
                for (int c = m - 1; c >= 1; c--) {
                    res[k++] = r * m + c;
                }
            } else {
                for (int c = 1; c < m; c++) {
                    res[k++] = r * m + c;
                }
            }
        }
        for (int r = n - 1; r >= 1; r--) {
            res[k++] = r * m;
        }
        return res;
    }

    /** Двигает голову по циклу cyc, пока длина строки ходов не станет total; голова должна стоять в cyc[0]. */
    static void followCycle(Game g, int[] cyc, int total) {
        int pos = 0;
        while (g.moves.length() < total) {
            int from = cyc[pos];
            pos = (pos + 1) % cyc.length;
            int to = cyc[pos];
            g.move(to == from + 1 ? 'R' : to == from - 1 ? 'L' : to > from ? 'D' : 'U');
        }
    }

    static char opposite(char d) {
        return d == 'U' ? 'D' : d == 'D' ? 'U' : d == 'L' ? 'R' : 'L';
    }

    static void padRandom(Game g, Random rnd, int total) {
        while (g.moves.length() < total) {
            g.move(DIRS.charAt(rnd.nextInt(4)));
        }
    }

    /** Дописывает никогда не появляющиеся яблоки в случайных клетках до общего числа a (если это допустимо). */
    static void fillExtra(Game g, Random rnd, int a) {
        g.finish();
        while (g.appleCnt < a && g.canAddExtra()) {
            g.addExtra(rnd.nextInt(g.n * g.m));
        }
    }

    static String lines(String... ls) {
        return String.join("\r\n", ls);
    }

    static String run(String input, boolean useBrute) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bos);
        Scanner in = new Scanner(input);
        if (useBrute) {
            brute.solve(in, out);
        } else {
            solver.solve(in, out);
        }
        out.flush();
        return new String(bos.toByteArray(), StandardCharsets.US_ASCII).trim();
    }

    static void emit(Game g, String expected) throws IOException {
        if (expected != null && !expected.equals(g.answer())) {
            throw new IllegalStateException("Тест " + (testNo + 1) + ": модель дала " + g.answer()
                    + ", ожидалось " + expected);
        }
        write(g.build(), g.answer(), g.work <= 30_000_000L);
    }

    static void emit(String input, String expected) throws IOException {
        write(input, expected, true);
    }

    private static void write(String input, String expected, boolean checkBrute) throws IOException {
        testNo++;
        validator.validate(input);
        String ans = run(input, false);
        if (!ans.equals(expected)) {
            throw new IllegalStateException("Тест " + testNo + ": solver = " + ans + ", ожидалось " + expected);
        }
        if (checkBrute) {
            String b = run(input, true);
            if (!b.equals(ans)) {
                throw new IllegalStateException("Тест " + testNo + ": solver = " + ans + ", brute = " + b);
            }
        }
        String name = String.format("%02d", testNo);
        Files.write(new File(DIR, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
        Files.write(new File(DIR, name + ".a").toPath(), ans.getBytes(StandardCharsets.US_ASCII));
        String head = input.substring(0, input.indexOf('\r'));
        int a = Integer.parseInt(input.split("\r\n", 3)[1]);
        int q = input.length() - input.lastIndexOf('\n') - 1;
        System.out.println(name + ": " + head + ", A=" + a + ", Q=" + q + " -> " + ans
                + (checkBrute ? " (brute ok)" : ""));
    }
}
