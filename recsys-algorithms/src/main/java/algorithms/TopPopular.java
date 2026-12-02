package algorithms;

import recommender.Rating;
import recommender.Recommendation;
import recommender.Recommender;
import repository.RatingRepository;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Top Popular recommender for cold-start users.
 * Optimized for MovieLens dataset characteristics (float ratings, 0.5 to 5.0 scale).
 */
public class TopPopular implements Recommender {

    private final RatingRepository database;
    private static final int MIN_RATINGS_COUNT = 20;

    /**
     * Construct with the rating data source.
     *
     * @param database the rating data source
     */
    public TopPopular(RatingRepository database) {
        this.database = database;
    }

    @Override
    public List<Recommendation> recommend(int userId, int k) {
        List<Rating> userRatings = database.findByUser(userId);

        Set<Integer> userRatedMovieIds = userRatings.stream()
                .map(Rating::getMovieId)
                .collect(Collectors.toSet());

        List<Rating> allRatings = database.findAll();

        Map<Integer, List<Rating>> ratingsByMovie = allRatings.stream()
                .collect(Collectors.groupingBy(Rating::getMovieId));

        List<Recommendation> popularMovies = new ArrayList<>();

        for (Map.Entry<Integer, List<Rating>> entry : ratingsByMovie.entrySet()) {
            int movieId = entry.getKey();

            if (userRatedMovieIds.contains(movieId)) {
                continue;
            }

            List<Rating> movieRatings = entry.getValue();
            if (movieRatings.size() < MIN_RATINGS_COUNT) {
                continue;
            }

            double sum = 0.0;
            for (Rating r : movieRatings) {
                sum += r.getValue();
            }
            double avgRating = sum / movieRatings.size();

            popularMovies.add(new Recommendation(movieId, (float) avgRating));
        }

        popularMovies.sort((a, b) -> {
            int cmp = Float.compare(b.getRating(), a.getRating());
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a.getMovieId(), b.getMovieId());
        });

        return popularMovies.subList(0, Math.min(k, popularMovies.size()));
    }
}