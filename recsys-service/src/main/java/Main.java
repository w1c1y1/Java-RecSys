import net.sourceforge.argparse4j.ArgumentParsers;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        var parser = ArgumentParsers.newFor("movies").build();

        parser.addArgument("menu").nargs("?").choices("menu");
        parser.addArgument("--user").type(Integer.class).setDefault(1);
        parser.addArgument("--data")
                .setDefault(System.getProperty("movies.data", "data/ml-1m"));

        var options = parser.parseArgsOrFail(args);

        int userId = options.getInt("user");

        if (userId < 1)
            throw new IllegalArgumentException("Invalid user ID.");

        try (Scanner input = new Scanner(System.in)) {
            Session session = Session.load(
                    Path.of(options.getString("data")), false
            );

            Service service = new Service(userId, session);

            new ConsoleUI(service, input).run();

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}