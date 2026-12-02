package recommender;


import java.util.*;

/**
 * Represents a user's rating for a specific movie.
 */

public class Rating {
    private final int userId;
    private final int movieId;
    private final float value;

    public Rating(int userId, int movieId, float value) {
        this.userId = userId;
        this.movieId = movieId;
        this.value = value;
    }

    public int getUserId() {
        return userId;
    }

    public int getMovieId() {
        return movieId;
    }

    public float getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.format("Rating{userId=%d, movieId=%d, value=%.2f}", userId, movieId, value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Rating rating = (Rating) obj;
        return userId == rating.userId && movieId == rating.movieId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, movieId);
    }
}
