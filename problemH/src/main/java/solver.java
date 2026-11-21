import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "H - Новогодняя гирлянда".
 * <p>
 * Количество секунд 1..T, кратных всем числам подмножества S, равно T / НОК(S).
 * Количество секунд, когда горит хотя бы одна лампочка, считается по формуле
 * включений-исключений: сумма по непустым S числа (-1)^(|S|+1) * T / НОК(S).
 * НОК подмножества получается из НОК подмножества без младшего элемента:
 * НОК(a, b) = a / НОД(a, b) * b. Если НОК превысил T, вклад подмножества и всех его
 * надмножеств равен 0, поэтому вместо НОК храним признак «больше T» (значение T + 1)
 * и не допускаем переполнения: a / g * b &gt; T проверяется как a / g &gt; T / b.
 * Второе число — T / НОК(всех p_i). Сложность O(2^N * log(max p)).
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        int n = in.nextInt();
        long t = in.nextLong();
        long[] p = new long[n];
        for (int i = 0; i < n; i++) {
            p[i] = in.nextLong();
        }

        long over = t + 1;
        long[] lcm = new long[1 << n];
        lcm[0] = 1;
        long any = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            int low = Integer.numberOfTrailingZeros(mask);
            long prev = lcm[mask & (mask - 1)];
            lcm[mask] = prev > t ? over : lcmCapped(prev, p[low], t);
            if (lcm[mask] <= t) {
                // промежуточные суммы могут выйти за long, но итог помещается в long,
                // а сложение long в Java идёт по модулю 2^64
                if (Integer.bitCount(mask) % 2 == 1) {
                    any += t / lcm[mask];
                } else {
                    any -= t / lcm[mask];
                }
            }
        }
        long full = lcm[(1 << n) - 1];
        long all = full > t ? 0 : t / full;
        out.print(any + " " + all);
    }

    private static long lcmCapped(long a, long b, long t) {
        long g = gcd(a, b);
        long x = a / g;
        if (x > t / b) {
            return t + 1;
        }
        return x * b;
    }

    private static long gcd(long a, long b) {
        while (b != 0) {
            long r = a % b;
            a = b;
            b = r;
        }
        return a;
    }
}
