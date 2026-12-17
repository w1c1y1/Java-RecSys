import recommender.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

public class Parser {
    private static final int RATING_COLUMNS  = 4;
    private static final int RATING_USER_ID  = 0;
    private static final int RATING_MOVIE_ID = 1;
    private static final int RATING_VALUE    = 2;

    private static final int MOVIE_COLUMNS = 3;
    private static final int MOVIE_ID      = 0;
    private static final int MOVIE_TITLE   = 1;
    private static final int MOVIE_GENRES  = 2;

    /////////////////////////////////////////////////////////////////////////////////////////

    public List<Rating> parseRatings(Path path) throws IOException {
        List<Rating> ratings = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            reader.readLine();

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank())
                    continue;

                String[] parts = parseCsvLine(line, lineNumber);

                if (parts.length != RATING_COLUMNS)
                    throw new IOException(
                        "Invalid number of columns in ratings at line " + lineNumber + ".");

                try {
                    ratings.add(new Rating(
                        Integer.parseInt(parts[RATING_USER_ID].trim()),
                        Integer.parseInt(parts[RATING_MOVIE_ID].trim()),
                        Float.parseFloat(parts[RATING_VALUE].trim())));

                } catch (NumberFormatException e) {
                    throw new IOException("Invalid rating data at line " + lineNumber + ".", e);
                }
            }
        }

        return ratings;
    }

    public List<Movie> parseMovies(Path path) throws IOException {
        List<Movie> movies = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {

            reader.readLine();

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank())
                    continue;

                String[] parts = parseCsvLine(line, lineNumber);

                if (parts.length != MOVIE_COLUMNS)
                    throw new IOException(
                        "Invalid number of columns in movies at line " + lineNumber + ".");

                try {
                    Set<String> genres = new HashSet<>();
                    if (!parts[MOVIE_GENRES].isBlank())
                        for (String genre : parts[MOVIE_GENRES].split("\\|"))
                                genres.add(genre.trim());

                    movies.add(new Movie(
                        Integer.parseInt(parts[MOVIE_ID].trim()),
                        parts[MOVIE_TITLE],
                        genres));

                } catch (NumberFormatException e) {
                    throw new IOException(
                        "Invalid movie data at line " + lineNumber + ".", e);
                }
            }
        }
        return movies;
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    private static String[] parseCsvLine(String line, int lineNumber) throws IOException {

        List<String> parts = new ArrayList<>();
        StringBuilder part = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    part.append('"');
                    i++;
                } else
                    inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                parts.add(part.toString());
                part.setLength(0);
            } else
                part.append(c);
        }

        if (inQuotes)
            throw new IOException("Unclosed quoted field at line " + lineNumber + ".");

        parts.add(part.toString());
        return parts.toArray(new String[0]);
    }
}
