package recommender;

import java.util.Locale;
import java.util.Objects;

public class Recommendation {

    private final Movie movie;
    private final float rating;

    public Recommendation(Movie movie, float rating) {
        this.movie = Objects.requireNonNull(movie);
        this.rating = rating;
    }

    public Movie getMovie() {
        return movie;
    }

    public int getMovieId() {
        return movie.getMovieId();
    }

    public float getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "[%d] %s   %.5f",
                movie.getMovieId(),
                movie.getTitle(),
                rating
        );
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Recommendation other
                && movie.equals(other.movie);
    }

    @Override
    public int hashCode() {
        return movie.hashCode();
    }
}