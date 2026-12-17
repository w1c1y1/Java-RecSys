import recommender.*;
import java.util.List;

public interface Repository {
    List<Movie> getMovies();
    List<Rating> getRatings();
    List<Rating> getRatingsByUserId(int userId);
    List<Rating> getRatingsByMovieId(int movieId);
    Movie getMovieById(int movieId);
    void addOrUpdateRating(Rating newRating);
}
