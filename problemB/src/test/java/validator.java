import java.math.BigInteger;

/**
 * Валидатор входа задачи "B - Six-Seven": ровно одно целое число N без знака и ведущих нулей,
 * 1 <= N <= 10^18, без других символов (допускается только завершающий перевод строки).
 */
public class validator {

    private static final BigInteger MAX_N = BigInteger.TEN.pow(18);

    static void validate(String input) {
        String s = input;
        if (s.endsWith("\r\n")) {
            s = s.substring(0, s.length() - 2);
        } else if (s.endsWith("\n")) {
            s = s.substring(0, s.length() - 1);
        }
        if (!s.matches("[1-9][0-9]*")) {
            throw new IllegalArgumentException("Ожидается одно натуральное число N без лишних символов, получено: \""
                    + input + "\"");
        }
        BigInteger n = new BigInteger(s);
        if (n.compareTo(MAX_N) > 0) {
            throw new IllegalArgumentException("N = " + s + " больше 10^18");
        }
    }
}
