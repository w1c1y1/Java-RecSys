import java.util.List;

public class Service {

    private static final int RECOMMENDATIONS_COUNT = 25;

    private final int userId;
    private final Repository repository;

    private final Recommender topPopular;
    private final Recommender userBasedCF;
    private final Recommender svd;
    private final Recommender twoTower;

    private boolean hasRatings;

    public Service(
        int userId,
        Repository repository,
        Recommender topPopular,
        Recommender userBasedCF,
        Recommender svd,
        Recommender twoTower) {

        this.userId      = userId;
        this.repository  = repository;
        this.topPopular  = topPopular;
        this.userBasedCF = userBasedCF;
        this.svd         = svd;
        this.twoTower    = twoTower;

        this.hasRatings  = !repository.getRatingsByUserId(userId).isEmpty();
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    public boolean hasRatings() {
        return hasRatings;
    }

    public List<Recommendation> getRecommendations(Algorithm algorithm) {
        Recommender recommender = hasRatings
            ? selectRecommender(algorithm)
            : topPopular;
        return List.copyOf(recommender.recommend(userId, RECOMMENDATIONS_COUNT));
    }

    public void rateMovie(int movieId, float value) {
        checkRatingValue(value);
        repository.addOrUpdateRating(new Rating(userId, movieId, value));
        hasRatings = true;
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    private static void checkRatingValue(float value) {
        if (!(0.5 <= value && value <= 5.0f) || 2*value != Math.round(2*value))
            throw new IllegalArgumentException(
                "Rating must be between 0.5 and 5.0 in increments of 0.5.");
    }

    private Recommender selectRecommender(Algorithm algorithm) {
        if (algorithm == Algorithm.TOP_POPULAR)
            return topPopular;
        if (algorithm == Algorithm.USER_BASED_CF)
            return userBasedCF;
        if (algorithm == Algorithm.SVD)
            return svd;
        if (algorithm == Algorithm.TWO_TOWER)
            return twoTower;
        throw new IllegalArgumentException("Unknown algorithm: " + algorithm + ".");
    }
}
