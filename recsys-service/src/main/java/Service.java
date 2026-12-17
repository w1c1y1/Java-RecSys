import recommender.*;
import algorithms.RecommendTopK;
import java.util.List;

public class Service {

    private static final int RECOMMENDATIONS_COUNT = 25;

    private final int userId;
    private final Repository repository;
    private final Recommender topPopular;
    private final Recommender userBasedCF;
    private final Recommender svd;

    public Service(int userId, Session session) {
        this.userId      = userId;
        this.repository  = session;
        this.topPopular  = new RecommendTopK(session);
        this.userBasedCF = (id, k) -> session.cf().recommend(id, k);
        this.svd         = (id, k) -> session.svd().recommend(id, k);
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    public boolean hasRatings() {
        return !repository.getRatingsByUserId(userId).isEmpty();
    }

    public List<Recommendation> getRecommendations(Algorithm algorithm) {
        Recommender recommender = hasRatings()
                ? selectRecommender(algorithm)
                : topPopular;

        return List.copyOf(recommender.recommend(userId, RECOMMENDATIONS_COUNT));
    }

    public void rateMovie(int movieId, float value) {
        repository.addOrUpdateRating(new Rating(userId, movieId, value));
    }

    /////////////////////////////////////////////////////////////////////////////////////////

    private Recommender selectRecommender(Algorithm algorithm) {
        if (algorithm == Algorithm.TOP_POPULAR)
            return topPopular;
        if (algorithm == Algorithm.USER_BASED_CF)
            return userBasedCF;
        if (algorithm == Algorithm.SVD)
            return svd;
        throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
    }
}
