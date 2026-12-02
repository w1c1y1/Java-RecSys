import org.junit.jupiter.api.Test;
import src.main.java.UserBasedCF;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserBasedCFTest {

    @Test
    void recommendsUnseenMoviesFromTheClosestCosineNeighbor() {
        RatingRepository repository = mock(RatingRepository.class);
        when(repository.findAll()).thenReturn(List.of(
                new Rating(1, 1, 5.0f),
                new Rating(1, 2, 3.0f),
                new Rating(2, 1, 5.0f),
                new Rating(2, 2, 3.0f),
                new Rating(2, 3, 4.0f),
                new Rating(3, 1, 1.0f),
                new Rating(3, 2, 5.0f),
                new Rating(3, 4, 5.0f)
        ));

        UserBasedCF recommender = new UserBasedCF(
                repository, 1, UserBasedCF.SimilarityMetric.COSINE);

        List<Recommendation> recommendations = recommender.recommend(1, 5);

        assertEquals(1, recommendations.size());
        assertEquals(3, recommendations.get(0).getMovieId());
        assertEquals(4.0f, recommendations.get(0).getRating(), 0.0001f);
    }

    @Test
    void pearsonRecommendationsExcludeNegativelyCorrelatedNeighbors() {
        RatingRepository repository = mock(RatingRepository.class);
        when(repository.findAll()).thenReturn(List.of(
                new Rating(1, 1, 5.0f),
                new Rating(1, 2, 3.0f),
                new Rating(1, 3, 1.0f),
                new Rating(2, 1, 5.0f),
                new Rating(2, 2, 3.0f),
                new Rating(2, 3, 1.0f),
                new Rating(2, 4, 4.0f),
                new Rating(3, 1, 1.0f),
                new Rating(3, 2, 3.0f),
                new Rating(3, 3, 5.0f),
                new Rating(3, 5, 5.0f)
        ));

        UserBasedCF recommender = new UserBasedCF(
                repository, 5, UserBasedCF.SimilarityMetric.PEARSON);

        List<Recommendation> recommendations = recommender.recommend(1, 5);

        assertEquals(1, recommendations.size());
        assertEquals(4, recommendations.get(0).getMovieId());
        assertEquals(3.75f, recommendations.get(0).getRating(), 0.0001f);
    }
}
