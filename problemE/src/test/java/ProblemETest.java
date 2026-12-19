import org.junit.Test;

import static org.junit.Assert.assertThrows;

public class ProblemETest extends TestBase {
    @Test
    public void solve() {
        checkSolution(solver::solve);
        checkSolution(brute::solve);
    }

    @Test
    public void invalidInputs() {
        String[] invalid = {"0 1", "501 5", "1 0\r\n0 0", "1 10001\r\n0 0",
                "2 1\r\n1 2", "2 5\r\n1 2\r\n1 2", "1 5\r\n10001 0", "1 5\r\n0 -10001",
                "1 5\r\n0 0 1", "1 5\r\n0 0\r\n1 2"};
        for (String input : invalid) {
            assertThrows(IllegalArgumentException.class, () -> validator.validate(input));
        }
    }
}
