import recommender.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepositoryByIra implements Repository {

    private final Map<Integer, Movie> movies;
    private final Map<Integer, Map<Integer, Rating>> ratingsByUser;
    private final Map<Integer, Map<Integer, Rating>> ratingsByMovie;

    public RepositoryByIra(List<Movie> movies, List<Rating> ratings) {
        this.movies         = new HashMap<>();
        this.ratingsByUser  = new HashMap<>();
        this.ratingsByMovie = new HashMap<>();

        for (Movie movie : movies)
            this.movies.put(movie.getMovieId(), movie);

        for (Rating rating : ratings) {
            ratingsByUser
                .computeIfAbsent(rating.getUserId(), id -> new HashMap<>())
                .put(rating.getMovieId(), rating);
            ratingsByMovie
                .computeIfAbsent(rating.getMovieId(), id -> new HashMap<>())
                .put(rating.getUserId(), rating);
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    @Override
    public List<Movie> getMovies() {
        return List.copyOf(movies.values());
    }

    @Override
    public List<Rating> getRatings() {
        List<Rating> allRatings = new ArrayList<>();
        for (Map<Integer, Rating> userRatings : ratingsByUser.values())
            allRatings.addAll(userRatings.values());
        return List.copyOf(allRatings);
    }

    @Override
    public List<Rating> getRatingsByUserId(int userId) {
        Map<Integer, Rating> userRatings = ratingsByUser.get(userId);
        return userRatings == null ? List.of() : List.copyOf(userRatings.values());
    }

    @Override
    public List<Rating> getRatingsByMovieId(int movieId) {
        Map<Integer, Rating> movieRatings = ratingsByMovie.get(movieId);
        return movieRatings == null ? List.of() : List.copyOf(movieRatings.values());
    }

    @Override
    public Movie getMovieById(int movieId) {
        return movies.get(movieId);
    }

    @Override
    public void addOrUpdateRating(Rating newRating) {
        int userId  = newRating.getUserId();
        int movieId = newRating.getMovieId();

        if (!movies.containsKey(movieId))
            throw new IllegalArgumentException("Movie with ID " + movieId + " not found.");

        Map<Integer, Rating> userRatings  = ratingsByUser.get(userId);
        Map<Integer, Rating> movieRatings = ratingsByMovie.get(movieId);

        boolean existsByUser  = userRatings  != null && userRatings.containsKey(movieId);
        boolean existsByMovie = movieRatings != null && movieRatings.containsKey(userId);

        if (existsByUser != existsByMovie)
            throw new IllegalStateException("Rating indexes are inconsistent.");

        ratingsByUser
            .computeIfAbsent(userId, id -> new HashMap<>())
            .put(movieId, newRating);
        ratingsByMovie
            .computeIfAbsent(movieId, id -> new HashMap<>())
            .put(userId, newRating);
    }
}
