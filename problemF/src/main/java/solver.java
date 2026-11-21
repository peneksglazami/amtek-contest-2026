import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "F - Лабубомат".
 * <p>
 * Коробки стоят по кругу, поэтому мысленно удваиваем строку: символ с индексом j (0-based)
 * равен S[j mod n]. Для каждого начала left = 0..n-1 по возрастанию находим наименьший
 * правый конец right, при котором окно [left, right) содержит все виды фигурок, встречающиеся
 * в строке (окно длины n их заведомо содержит). Правый конец при росте left не убывает —
 * классические два указателя со счётчиками 26 букв. Обновляем ответ только при строго меньшей
 * длине, поэтому среди окон минимальной длины запоминается окно с наименьшим началом.
 * Сложность O(n) по времени и памяти.
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        int n = s.length();
        int[] c = new int[n];
        boolean[] present = new boolean[26];
        int kinds = 0;
        for (int i = 0; i < n; i++) {
            c[i] = s.charAt(i) - 'a';
            if (!present[c[i]]) {
                present[c[i]] = true;
                kinds++;
            }
        }

        int[] cnt = new int[26];
        int have = 0;
        int right = 0;
        int bestLen = n + 1;
        int bestStart = 0;
        for (int left = 0; left < n; left++) {
            while (have < kinds) {
                int x = c[right % n];
                if (cnt[x]++ == 0) {
                    have++;
                }
                right++;
            }
            if (right - left < bestLen) {
                bestLen = right - left;
                bestStart = left;
            }
            int x = c[left];
            if (--cnt[x] == 0) {
                have--;
            }
        }
        out.print(bestLen + " " + (bestStart + 1));
    }
}
