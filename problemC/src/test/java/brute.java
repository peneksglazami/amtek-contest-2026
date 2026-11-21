import java.io.PrintStream;
import java.util.Scanner;

/**
 * Перебор для задачи "C - Сделай 2027": каждая расстановка — число в системе счисления по основанию 3
 * (0 — ничего, 1 — "+", 2 — "-"), выражение собирается в строку и вычисляется разбором строки.
 */
public class brute {

    static void solve(Scanner in, PrintStream out) {
        String s = in.next();
        int gaps = s.length() - 1;
        int total = 1;
        for (int i = 0; i < gaps; i++) {
            total *= 3;
        }
        int count = 0;
        for (int mask = 0; mask < total; mask++) {
            StringBuilder expr = new StringBuilder();
            expr.append(s.charAt(0));
            int m = mask;
            for (int i = 1; i < s.length(); i++) {
                int op = m % 3;
                m /= 3;
                if (op == 1) {
                    expr.append('+');
                } else if (op == 2) {
                    expr.append('-');
                }
                expr.append(s.charAt(i));
            }
            if (evaluate(expr.toString()) == 2027) {
                count++;
            }
        }
        out.print(count);
    }

    private static long evaluate(String expr) {
        long result = 0;
        int start = 0;
        int sign = 1;
        for (int i = 1; i <= expr.length(); i++) {
            if (i == expr.length() || expr.charAt(i) == '+' || expr.charAt(i) == '-') {
                result += sign * Long.parseLong(expr.substring(start, i));
                if (i < expr.length()) {
                    sign = expr.charAt(i) == '+' ? 1 : -1;
                }
                start = i + 1;
            }
        }
        return result;
    }
}
