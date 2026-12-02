package recommender;


/**
 * Represents a recommendation result - a movie with a predicted rating.
 */
public class Recommendation {
    private final int movieId;
    private final float rating;

    public Recommendation(int movieId, float rating) {
        this.movieId = movieId;
        this.rating = rating;
    }

    public int getMovieId() {
        return movieId;
    }

    public float getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return String.format("Recommendation{movieId=%d, rating=%.4f}", movieId, rating);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Recommendation that = (Recommendation) obj;
        return movieId == that.movieId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(movieId);
    }
}
