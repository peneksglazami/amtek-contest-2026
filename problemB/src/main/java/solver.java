import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * Решение задачи "B - Six-Seven".
 * <p>
 * Нужно найти число пар целых неотрицательных (a, b) с 6a + 7b = N и минимум a + b.
 * Так как 7 = 6 + 1, имеем 6a + 7b = 6(a + b) + b, поэтому b сравнимо с N по модулю 6.
 * Наименьшее подходящее b0 = N mod 6, остальные b = b0 + 6t, пока 7b не превосходит N.
 * Количество слагаемых a + b = (N - b) / 6 минимально при наибольшем b. Сложность O(1).
 */
public class solver {

    public static void main(String[] args) throws FileNotFoundException {
        try (Scanner in = new Scanner(new File("input.txt"))) {
            solve(in, System.out);
        }
    }

    static void solve(Scanner in, PrintStream out) {
        long n = in.nextLong();
        long b0 = n % 6;
        if (7 * b0 > n) {
            out.println("0 -1");
            return;
        }
        long count = (n - 7 * b0) / 42 + 1;
        long bMax = b0 + 6 * (count - 1);
        long minTerms = (n - bMax) / 6;
        out.println(count + " " + minTerms);
    }
}
