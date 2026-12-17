import algorithms.SVDRecommender;
import algorithms.UserBasedCF;
import evaluation.Dataset;
import recommender.*;
import repository.RatingRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

public final class Session extends RepositoryByIra implements RatingRepository {
    final Dataset dataset;
    final String name = "ml-1m";
    private Recommender cf;
    private Recommender svd;

    private Session(List<Movie> movies, Dataset dataset) {
        super(movies, dataset.getTrain());
        this.dataset = dataset;
    }

    public static Session load(Path dir, boolean evaluation) throws IOException {
        Parser parser = new Parser();

        Path csv = Files.createTempFile("ml-1m-", ".csv");

        try {
            convert(dir.resolve("movies.dat"), csv, "movieId,title,genres");

            List<Movie> movies = parser.parseMovies(csv);

            convert(dir.resolve("ratings.dat"), csv,
                    "userId,movieId,rating,timestamp");

            List<Rating> ratings = parser.parseRatings(csv);

            if (movies.isEmpty() || ratings.isEmpty())
                throw new IOException("Empty dataset.");

            Dataset dataset = evaluation ? Dataset.split(ratings) : new Dataset(ratings, List.of());

            return new Session(movies, dataset);

        } finally {
            Files.deleteIfExists(csv);
        }
    }

    private static void convert(
            Path dat,
            Path csv,
            String header
    ) throws IOException {

        try (var reader = Files.newBufferedReader(
                    dat, StandardCharsets.ISO_8859_1);
             var writer = Files.newBufferedWriter(csv)) {

            writer.write(header);
            writer.newLine();

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank())
                    continue;

                String[] fields = line.split("::", -1);

                for (int i = 0; i < fields.length; i++) {
                    if (i > 0)
                        writer.write(',');

                    writer.write('"');
                    writer.write(fields[i].replace("\"", "\"\""));
                    writer.write('"');
                }

                writer.newLine();
            }
        }
    }

    @Override
    public List<Rating> findByUser(int id) {
        return getRatingsByUserId(id);
    }

    @Override
    public List<Rating> findByItem(int id) {
        return getRatingsByMovieId(id);
    }

    @Override
    public List<Rating> findAll() {
        return getRatings();
    }

    @Override
    public void addOrUpdateRating(Rating rating) {
        float value = rating.getValue();

        if (rating.getUserId() < 1)
            throw new IllegalArgumentException("Invalid user ID.");

        if (!(value >= 1 && value <= 5)
                || value * 2 != Math.round(value * 2))
            throw new IllegalArgumentException("Invalid rating.");

        super.addOrUpdateRating(rating);

        reload();
    }

    Recommender cf() {
        if (cf == null)
            cf = new UserBasedCF(this);

        return cf;
    }

    Recommender svd() {
        if (svd == null)
            svd = new SVDRecommender(this, 1.0);

        return svd;
    }

    void reload() {
        cf = null;
        svd = null;
    }
}