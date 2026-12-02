package recommender;

import java.util.*;

/**
 * Represents a movie with its metadata.
 */
public class Movie {
    private final int movieId;
    private final String title;
    private final Set<String> genres;

    public Movie(int movieId, String title, Set<String> genres) {
        this.movieId = movieId;
        this.title = title;
        this.genres = genres != null ? new HashSet<>(genres) : new HashSet<>();
    }

    public int getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public Set<String> getGenres() {
        return Collections.unmodifiableSet(genres);
    }

    @Override
    public String toString() {
        return String.format("Movie{movieId=%d, title='%s', genres=%s}", movieId, title, genres);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Movie movie = (Movie) obj;
        return movieId == movie.movieId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(movieId);
    }
}
