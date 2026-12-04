import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.fail;

public class TestBase {

    @FunctionalInterface
    interface Solver {
        void solve(Scanner in, PrintStream out);
    }

    private boolean contentEquals(String expected, String actual) {
        try (Scanner expectedLines = new Scanner(expected);
             Scanner actualLines = new Scanner(actual)) {
            while (expectedLines.hasNext() && actualLines.hasNext()) {
                if (!expectedLines.nextLine().trim().equals(actualLines.nextLine().trim())) {
                    return false;
                }
            }
            return !(expectedLines.hasNext() || actualLines.hasNext());
        }
    }

    protected void checkSolution(Solver solver) {
        Path resources = Paths.get("src/test/resources");
        List<Path> tests;
        try (Stream<Path> paths = Files.walk(resources)) {
            tests = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().matches("[0-9]{2}"))
                    .sorted()
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new AssertionError("Cannot list tests in " + resources, e);
        }
        if (tests.isEmpty()) {
            fail("No tests found in " + resources);
        }

        List<String> errors = new ArrayList<>();
        for (Path test : tests) {
            Path answer = resources.resolve(test.getFileName() + ".a");
            try {
                String expected = new String(Files.readAllBytes(answer), StandardCharsets.UTF_8);
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                try (Scanner in = new Scanner(test, StandardCharsets.UTF_8.name()).useLocale(Locale.US);
                     PrintStream out = new PrintStream(buffer, false, StandardCharsets.UTF_8.name())) {
                    solver.solve(in, out);
                    if (in.ioException() != null) {
                        throw in.ioException();
                    }
                }
                String actual = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                if (!contentEquals(expected, actual)) {
                    errors.add("Correct answer in " + answer + ":\n" + expected + "\nWrong answer:\n" + actual);
                }
            } catch (IOException e) {
                throw new AssertionError("Cannot read test " + test + " or answer " + answer, e);
            }
        }
        if (!errors.isEmpty()) {
            fail(String.join("\n\n", errors));
        }
    }
}
