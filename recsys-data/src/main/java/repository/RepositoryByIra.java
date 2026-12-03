import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public class RepositoryByIra implements Repository {

    private static final Comparator<Rating> BY_USER_THEN_MOVIE =
        Comparator.comparingInt(Rating::getUserId).thenComparingInt(Rating::getMovieId);
    private static final Comparator<Rating> BY_MOVIE_THEN_USER =
        Comparator.comparingInt(Rating::getMovieId).thenComparingInt(Rating::getUserId);

    private final List<Movie> movies;
    private final List<Rating> ratingsByUser;
    private final List<Rating> ratingsByMovie;
    private final List<Rating> ratingsView;

    public RepositoryByIra(List<Movie> movies, List<Rating> ratings) {
        List<Movie> sortedMovies = new ArrayList<>(movies);
        sortedMovies.sort(Comparator.comparingInt(Movie::getMovieId));
        this.movies = List.copyOf(sortedMovies);

        ratingsByUser = new ArrayList<>(ratings);
        ratingsByUser.sort(BY_USER_THEN_MOVIE);

        ratingsByMovie = new ArrayList<>(ratings);
        ratingsByMovie.sort(BY_MOVIE_THEN_USER);

        ratingsView = Collections.unmodifiableList(ratingsByUser);
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    @Override 
    public List<Movie> getMovies() {
        return movies;
    }

    @Override
    public List<Rating> getRatings() {
        return ratingsView;
    }

    @Override
    public List<Rating> getRatingsByUserId(int userId) {
        return getAllById(ratingsByUser, userId, Rating::getUserId);
    }

    @Override
    public List<Rating> getRatingsByMovieId(int movieId) {
        return getAllById(ratingsByMovie, movieId, Rating::getMovieId);
    }

    @Override
    public Movie getMovieById(int movieId) {
        int index = lowerBound(movies, movieId, Movie::getMovieId);
        if (index < movies.size() && movies.get(index).getMovieId() == movieId)
            return movies.get(index);
        return null;
    }

    @Override
    public void addOrUpdateRating(Rating newRating) {
        int movieId = newRating.getMovieId();

        if (getMovieById(movieId) == null)
            throw new IllegalArgumentException("Movie with ID " + movieId + " not found.");

        int userIndex  = Collections.binarySearch(ratingsByUser, newRating, BY_USER_THEN_MOVIE);
        int movieIndex = Collections.binarySearch(ratingsByMovie, newRating, BY_MOVIE_THEN_USER);

        if (userIndex >= 0 && movieIndex >= 0) {
            ratingsByUser.set(userIndex, newRating);
            ratingsByMovie.set(movieIndex, newRating);
        } else if (userIndex < 0 && movieIndex < 0) {
            ratingsByUser.add(-userIndex - 1, newRating);
            ratingsByMovie.add(-movieIndex - 1, newRating);
        } else
            throw new IllegalStateException("Rating indexes are inconsistent.");
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    private static <T> List<T> getAllById(List<T> list, int id, ToIntFunction<T> getId) {
        return List.copyOf(list.subList(
            lowerBound(list, id, getId),
            upperBound(list, id, getId)));
    }

    private static <T> int lowerBound(List<T> list, int id, ToIntFunction<T> getId) {
        int left  = 0;
        int right = list.size();
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (getId.applyAsInt(list.get(mid)) < id)
                left = mid + 1;
            else
                right = mid;
        }
        return left;
    }

    private static <T> int upperBound(List<T> list, int id, ToIntFunction<T> getId) {
        int left  = 0;
        int right = list.size();
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (getId.applyAsInt(list.get(mid)) <= id)
                left = mid + 1;
            else
                right = mid;
        }
        return left;
    }
}
