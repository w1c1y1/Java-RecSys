package evaluation;

import recommender.Rating;
import recommender.Recommendation;
import recommender.Recommender;
import recommender.RatingRepository;

import java.util.*;
import java.util.stream.Collectors;


/**
 * src.main.java.Evaluation utilities for recommender systems.
 * Computes standard IR metrics: Precision, Recall, NDCG, RMSE.
 */
public class Evaluation {

    /**
     * Result container for evaluation metrics.
     */
    public static class EvaluationResult {
        private final double precision;
        private final double recall;
        private final double ndcg;
        private final double rmse;
        private final int numUsers;

        public EvaluationResult(double precision, double recall, double ndcg, double rmse, int numUsers) {
            this.precision = precision;
            this.recall = recall;
            this.ndcg = ndcg;
            this.rmse = rmse;
            this.numUsers = numUsers;
        }

        public double getPrecision() { return precision; }
        public double getRecall() { return recall; }
        public double getNdcg() { return ndcg; }
        public double getRmse() { return rmse; }
        public int getNumUsers() { return numUsers; }

        @Override
        public String toString() {
            return String.format(
                    "EvaluationResult{precision=%.4f, recall=%.4f, ndcg=%.4f, rmse=%.4f, numUsers=%d}",
                    precision, recall, ndcg, rmse, numUsers
            );
        }
    }

    /**
     * Evaluate a recommender on a dataset.
     *
     * For each user in the test set:
     * 1. Build a repository from the training data
     * 2. Generate recommendations using the recommender
     * 3. Compare against the user's test ratings
     *
     * A recommendation is considered "relevant" if the user rated that movie
     * >= 4.0 in the test set.
     *
     * @param rec      the recommender to evaluate
     * @param dataset  the train/test dataset
     * @param k        number of recommendations to generate
     * @return evaluation metrics
     */
    public EvaluationResult evaluate(Recommender rec, Dataset dataset, int k) {
        InMemoryRatingRepository trainRepo = new InMemoryRatingRepository(dataset.getTrain());

        Map<Integer, List<Rating>> testByUser = new HashMap<>();
        for (Rating r : dataset.getTest()) {
            testByUser.computeIfAbsent(r.getUserId(), u -> new ArrayList<>()).add(r);
        }

        double totalPrecision = 0;
        double totalRecall = 0;
        double totalNdcg = 0;
        double totalSquaredError = 0;
        int errorCount = 0;
        int numUsers = 0;

        for (Map.Entry<Integer, List<Rating>> entry : testByUser.entrySet()) {
            int userId = entry.getKey();
            List<Rating> testRatings = entry.getValue();

            List<Recommendation> recommendations = rec.recommend(userId, k);

            if (recommendations.isEmpty()) continue;

            Set<Integer> relevantItems = testRatings.stream()
                    .filter(r -> r.getValue() >= 4.0)
                    .map(Rating::getMovieId)
                    .collect(Collectors.toSet());

            if (relevantItems.isEmpty()) continue;

            Set<Integer> recommendedItems = recommendations.stream()
                    .map(Recommendation::getMovieId)
                    .collect(Collectors.toSet());

            long hits = recommendedItems.stream()
                    .filter(relevantItems::contains)
                    .count();
            double precision = (double) hits / recommendations.size();
            totalPrecision += precision;

            double recall = (double) hits / relevantItems.size();
            totalRecall += recall;

            double ndcg = computeNDCG(recommendations, relevantItems, k);
            totalNdcg += ndcg;

            Map<Integer, Float> testRatingMap = new HashMap<>();
            for (Rating r : testRatings) {
                testRatingMap.put(r.getMovieId(), r.getValue());
            }

            for (Recommendation rec_item : recommendations) {
                if (testRatingMap.containsKey(rec_item.getMovieId())) {
                    float actual = testRatingMap.get(rec_item.getMovieId());
                    float predicted = rec_item.getRating();
                    totalSquaredError += Math.pow(actual - predicted, 2);
                    errorCount++;
                }
            }

            numUsers++;
        }

        if (numUsers == 0) {
            return new EvaluationResult(0, 0, 0, 0, 0);
        }

        double avgPrecision = totalPrecision / numUsers;
        double avgRecall = totalRecall / numUsers;
        double avgNdcg = totalNdcg / numUsers;
        double rmse = errorCount > 0 ? Math.sqrt(totalSquaredError / errorCount) : 0;

        return new EvaluationResult(avgPrecision, avgRecall, avgNdcg, rmse, numUsers);
    }

    /**
     * Compute NDCG@k (Normalized Discounted Cumulative Gain).
     */
    private double computeNDCG(List<Recommendation> recommendations, Set<Integer> relevantItems, int k) {
        double dcg = 0;
        for (int i = 0; i < Math.min(k, recommendations.size()); i++) {
            if (relevantItems.contains(recommendations.get(i).getMovieId())) {
                dcg += 1.0 / Math.log2(i + 2);
            }
        }

        double idcg = 0;
        int idealHits = Math.min(k, relevantItems.size());
        for (int i = 0; i < idealHits; i++) {
            idcg += 1.0 / Math.log2(i + 2);
        }

        return idcg > 0 ? dcg / idcg : 0;
    }
}