import recommender.Recommendation;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private final Service service;
    private final Scanner scanner;

    public ConsoleUI(Service service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    public static void main(String[] args) {
        Main.main(args);
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== Movie Recommendation System ===");
            System.out.println("[1] Get recommendations");
            System.out.println("[2] Rate a movie");
            System.out.println("[0] Exit");
            System.out.print("Choose a command: ");

            if (!scanner.hasNextLine())
                return;

            String input = scanner.nextLine().trim();

            if (input.equals("1"))
                showRecommendations();
            else if (input.equals("2"))
                rateMovie();
            else if (input.equals("0")) {
                System.out.println("Goodbye!");
                return;
            } else
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    private void showRecommendations() {
        Algorithm algorithm = Algorithm.TOP_POPULAR;

        if (!service.hasRatings())
            System.out.println("You haven't rated any movies yet. Showing popular movies.");
        else if ((algorithm = chooseAlgorithm()) == null)
            return;

        List<Recommendation> recommendations = service.getRecommendations(algorithm);
        if (recommendations.isEmpty()) {
            System.out.println("No recommendations found.");
            return;
        }

        for (int i = 0; i < recommendations.size(); i++)
            System.out.println((i + 1) + ". " + recommendations.get(i));
    }

    private Algorithm chooseAlgorithm() {
        Algorithm[] algorithms = Algorithm.values();

        while (true) {
            System.out.println("Choose a recommendation algorithm:");

            for (int i = 0; i < algorithms.length; i++)
                System.out.println("[" + (i + 1) + "] " + algorithms[i].getTitle());

            System.out.println("[0] Back to main menu");
            System.out.print("Enter your choice: ");

            if (!scanner.hasNextLine())
                 return null;

            int input;

            try {
                input = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number.");
                continue;
            }

            if (input == 0)
                return null;

            if (1 <= input && input <= algorithms.length)
                return algorithms[input - 1];

            System.out.println("Invalid choice. Please try again.");
        }
    }

    private void rateMovie() {
        System.out.print("Enter a movie ID: ");

        if (!scanner.hasNextLine())
            return;

        int movieId;

        try {
            movieId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid movie ID. Please enter a whole number.");
            return;
        }

        System.out.print("Enter a rating from 0.5 to 5.0 in increments of 0.5: ");

        if (!scanner.hasNextLine())
            return;

        float value;

        try {
            value = Float.parseFloat(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid rating. Please enter a number, such as 4.5.");
            return;
        }

        try {
            service.rateMovie(movieId, value);
            System.out.println("Rating applied for this session only.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not save your rating: " + e.getMessage());
        }
    }
}
