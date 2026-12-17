package repository;

import recommender.*;
import java.util.List;

public interface RatingRepository {
    Movie getMovieById(int movieId);
    List<Rating> findByUser(int userId);
    List<Rating> findByItem(int movieId);
    List<Rating> findAll();
}