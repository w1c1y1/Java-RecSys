import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        int userId = 1;
        String data = System.getProperty("movies.data", "data/ml-1m");

        for (int i = 0; i < args.length; i += 2) {
            if (i + 1 >= args.length)
                throw new IllegalArgumentException("Missing argument value.");

            switch (args[i]) {
                case "--user" -> userId = Integer.parseInt(args[i + 1]);
                case "--data" -> data = args[i + 1];
                default -> throw new IllegalArgumentException("Unknown argument.");
            }
        }

        if (userId < 1)
            throw new IllegalArgumentException("Invalid user ID.");

        try (Scanner scanner = new Scanner(System.in)) {
            Session session = Session.load(Path.of(data), false);
            Service service = new Service(userId, session);

            new ConsoleUI(service, scanner).run();

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}