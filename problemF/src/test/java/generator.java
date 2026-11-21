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
 * Генератор тестов задачи "F - Лабубомат". Запуск из каталога problemF.
 * <p>
 * Тесты (вход -> ответ "L i"):
 * <pre>
 * 01  abcab -> 3 1                 пример 1
 * 02  abbbc -> 3 4                 пример 2: дуга b, c, a через границу круга; ничья с началом 5
 * 03  a -> 1 1                     минимальный вход
 * 04  ab -> 2 1                    n = 2, все различны
 * 05  zzzzzzz -> 1 1               один вид фигурок
 * 06  abc...z -> 26 1              все 26 букв по разу: ответ n 1
 * 07  bcbba -> 3 5                 единственная лучшая дуга начинается в коробке n
 * 08  abbbbbbbbc -> 3 9            без учёта круга получилось бы 10 1
 * 09  abcabcabc -> 3 1             много равных дуг (с "&lt;=" вместо "&lt;" вышло бы 3 9)
 * 10  z^5 a z^8 b z^5 -> 10 6      виды не с начала алфавита, лучшая дуга без перехода
 * 11  случайный n = 8, 3 вида -> 3 3        сверен с перебором
 * 12  случайный n = 15, 4 вида -> 5 7       сверен с перебором
 * 13  случайный n = 30, 2 вида, редкая b -> 2 14   сверен с перебором
 * 14  случайный n = 60, 6 видов -> 6 27     сверен с перебором
 * 15  a^200000 -> 1 1              максимум, один вид
 * 16  a^199999 b -> 2 199999       максимум; наивное "расширяем от каждого начала" — O(n^2)
 * 17  b a^199999 -> 2 1            максимум, лучшая дуга в начале и на стыке
 * 18  a в 1, c в 100001, остальные b -> 100001 1   ответ ~ n/2: валит O(n*L) с отсечением
 * 19  a в 30000, c в 160000, остальные b -> 70001 160000   длинная дуга через границу
 * 20  случайный максимум, 26 видов -> 35 24818               короткий ответ
 * 21  случайный максимум из a..y, z только в коробке n -> 73 199968   дуга через границу
 * 22  y в коробке 1, z в коробке n, остальные случайные a..x -> 47 199986   дуга через границу
 * 23  "abc...z" по кругу, n = 200000 -> 26 1               много равных дуг
 * 24  26 блоков a..z случайных длин -> 159599 68495         ответ почти n, через границу
 * 25  всё a, остальные 25 букв по разу в случайных местах -> 176545 23033   длинный ответ
 * 26  случайный максимум a/b, по одной c и d далеко друг от друга -> 76439 123482   длинный ответ
 * </pre>
 */
public class generator {

    private static final int MAX_N = 200000;
    private static final int BRUTE_LIMIT = 60;

    private static final List<String> inputs = new ArrayList<>();
    private static final List<String> expected = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        add("abcab", "3 1");
        add("abbbc", "3 4");
        add("a", "1 1");
        add("ab", "2 1");
        add("zzzzzzz", "1 1");
        add("abcdefghijklmnopqrstuvwxyz", "26 1");
        add("bcbba", "3 5");
        add("abbbbbbbbc", "3 9");
        add("abcabcabc", "3 1");
        add(repeat('z', 5) + "a" + repeat('z', 8) + "b" + repeat('z', 5), "10 6");

        Random rnd = new Random(20261121L);
        add(random(rnd, 8, "abc"), null);
        add(random(rnd, 15, "abcd"), null);
        add(random(rnd, 30, "aaaaaaaaab"), null);
        add(random(rnd, 60, "abcdef"), null);

        int n = MAX_N;
        add(repeat('a', n), "1 1");
        add(repeat('a', n - 1) + "b", "2 199999");
        add("b" + repeat('a', n - 1), "2 1");

        char[] t = fill(n, 'b');
        t[0] = 'a';
        t[100000] = 'c';
        add(new String(t), "100001 1");

        t = fill(n, 'b');
        t[30000 - 1] = 'a';
        t[160000 - 1] = 'c';
        add(new String(t), "70001 160000");

        add(random(rnd, n, "abcdefghijklmnopqrstuvwxyz"), null);

        t = random(rnd, n, "abcdefghijklmnopqrstuvwxy").toCharArray();
        t[n - 1] = 'z';
        add(new String(t), null);

        t = random(rnd, n, "abcdefghijklmnopqrstuvwx").toCharArray();
        t[0] = 'y';
        t[n - 1] = 'z';
        add(new String(t), null);

        StringBuilder periodic = new StringBuilder();
        for (int i = 0; i < n; i++) {
            periodic.append((char) ('a' + i % 26));
        }
        add(periodic.toString(), "26 1");

        int[] cut = new int[25];
        for (int k = 0; k < 25; k++) {
            cut[k] = 1 + rnd.nextInt(n - 1);
        }
        java.util.Arrays.sort(cut);
        StringBuilder blocks = new StringBuilder();
        for (int i = 0, k = 0; i < n; i++) {
            while (k < 25 && cut[k] <= i) {
                k++;
            }
            blocks.append((char) ('a' + k));
        }
        add(blocks.toString(), null);

        t = fill(n, 'a');
        for (char ch = 'b'; ch <= 'z'; ch++) {
            int p;
            do {
                p = rnd.nextInt(n);
            } while (t[p] != 'a');
            t[p] = ch;
        }
        add(new String(t), null);

        t = random(rnd, n, "ab").toCharArray();
        int pc = rnd.nextInt(n);
        int pd;
        do {
            pd = rnd.nextInt(n);
        } while (Math.abs(pd - pc) < n / 4 || Math.abs(pd - pc) > 3 * n / 4);
        t[pc] = 'c';
        t[pd] = 'd';
        add(new String(t), null);

        File dir = new File("src/test/resources");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("Не удалось создать " + dir);
        }
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) {
                if (f.isFile() && !f.delete()) {
                    throw new IOException("Не удалось удалить " + f);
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
            String byNext = byNextOccurrence(input);
            if (!answer.equals(byNext)) {
                throw new IllegalStateException("Тест " + name + ": эталон " + answer
                        + ", проверка через следующие вхождения " + byNext);
            }
            if (input.length() <= BRUTE_LIMIT) {
                String bruteAnswer = run(input, true);
                if (!answer.equals(bruteAnswer)) {
                    throw new IllegalStateException("Тест " + name + ": эталон " + answer + ", перебор " + bruteAnswer);
                }
            }

            Files.write(new File(dir, name).toPath(), input.getBytes(StandardCharsets.US_ASCII));
            Files.write(new File(dir, name + ".a").toPath(), answer.getBytes(StandardCharsets.US_ASCII));
            String shown = input.length() <= BRUTE_LIMIT ? input : "n = " + input.length();
            System.out.println(name + ": " + shown + " -> " + answer);
        }
    }

    private static void add(String input, String answer) {
        inputs.add(input);
        expected.add(answer);
    }

    private static String repeat(char ch, int count) {
        return new String(fill(count, ch));
    }

    private static char[] fill(int count, char ch) {
        char[] t = new char[count];
        java.util.Arrays.fill(t, ch);
        return t;
    }

    private static String random(Random rnd, int n, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(alphabet.charAt(rnd.nextInt(alphabet.length())));
        }
        return sb.toString();
    }

    /**
     * Независимая проверка: для каждого начала i кратчайшая подходящая дуга заканчивается
     * на самом дальнем из ближайших (по кругу, начиная с i) вхождений каждого вида. O(26*n).
     */
    private static String byNextOccurrence(String s) {
        int n = s.length();
        boolean[] present = new boolean[26];
        for (int i = 0; i < n; i++) {
            present[s.charAt(i) - 'a'] = true;
        }
        int[] last = new int[26];
        int bestLen = Integer.MAX_VALUE;
        int bestStart = -1;
        for (int j = 2 * n - 1; j >= 0; j--) {
            last[s.charAt(j % n) - 'a'] = j;
            if (j < n) {
                int len = 0;
                for (int c = 0; c < 26; c++) {
                    if (present[c]) {
                        len = Math.max(len, last[c] - j + 1);
                    }
                }
                if (len <= bestLen) {
                    bestLen = len;
                    bestStart = j;
                }
            }
        }
        return bestLen + " " + (bestStart + 1);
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
