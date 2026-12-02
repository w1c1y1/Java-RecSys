package algorithms;

import com.recommender.model.Rating;
import com.recommender.model.Recommendation;
import com.recommender.repository.RatingRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * User-Based Collaborative Filtering recommender.
 *
 * Algorithm:
 * 1. For a target user, find all users who share at least one commonly rated movie.
 * 2. Compute similarity between the target user and every other user using
 *    cosine similarity (or Pearson correlation).
 * 3. Select the top-k most similar users (nearest neighbors).
 * 4. For every movie that neighbors have rated but the target user has NOT rated,
 *    predict a rating using a weighted average of the neighbors' ratings.
 * 5. Return the top-k candidate movies sorted by predicted rating (descending).
 *
 * Prediction formula (mean-centered):
 *   pred(u, i) = mean_u + Σ(sim(u,v) * (r(v,i) - mean_v)) / Σ|sim(u,v)|
 *
 * where the sum is over all neighbors v who rated item i and sim(u,v) > 0.
 */
public class UserBasedCF implements Recommender {

    /**
     * Similarity metric options.
     */
    public enum SimilarityMetric {
        COSINE,
        PEARSON
    }

    private final RatingRepository repository;
    private final int numNeighbors;
    private final SimilarityMetric metric;

    private final Map<Integer, Map<Integer, Float>> userRatingsMap;
    private final Map<Integer, Double> userMeans;
    private final Set<Integer> allUserIds;

    /**
     * Construct with default settings: 50 neighbors, cosine similarity.
     */
    public UserBasedCF(RatingRepository repository) {
        this(repository, 50, SimilarityMetric.COSINE);
    }

    /**
     * Construct with specified number of neighbors and cosine similarity.
     */
    public UserBasedCF(RatingRepository repository, int numNeighbors) {
        this(repository, numNeighbors, SimilarityMetric.COSINE);
    }

    /**
     * Full constructor.
     *
     * @param repository   the rating data source
     * @param numNeighbors number of nearest neighbors to use (k-NN)
     * @param metric       similarity metric to use
     */
    public UserBasedCF(RatingRepository repository, int numNeighbors, SimilarityMetric metric) {
        this.repository = repository;
        this.numNeighbors = numNeighbors;
        this.metric = metric;

        this.userRatingsMap = new HashMap<>();
        this.userMeans = new HashMap<>();

        List<Rating> allRatings = repository.findAll();
        for (Rating r : allRatings) {
            userRatingsMap
                    .computeIfAbsent(r.getUserId(), k -> new HashMap<>())
                    .put(r.getMovieId(), r.getValue());
        }

        for (Map.Entry<Integer, Map<Integer, Float>> entry : userRatingsMap.entrySet()) {
            double sum = 0;
            for (float val : entry.getValue().values()) {
                sum += val;
            }
            userMeans.put(entry.getKey(), sum / entry.getValue().size());
        }

        this.allUserIds = new HashSet<>(userRatingsMap.keySet());
    }

    @Override
    public List<Recommendation> recommend(int userId, int k) {
        Map<Integer, Float> targetUserRatings = userRatingsMap.get(userId);
        if (targetUserRatings == null || targetUserRatings.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map.Entry<Integer, Double>> similarities = computeAllSimilarities(userId);

        List<Map.Entry<Integer, Double>> neighbors = similarities.stream()
                .filter(e -> e.getValue() > 0)
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(numNeighbors)
                .collect(Collectors.toList());

        if (neighbors.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Integer> candidateMovies = new HashSet<>();
        for (Map.Entry<Integer, Double> neighbor : neighbors) {
            Map<Integer, Float> neighborRatings = userRatingsMap.get(neighbor.getKey());
            if (neighborRatings != null) {
                for (int movieId : neighborRatings.keySet()) {
                    if (!targetUserRatings.containsKey(movieId)) {
                        candidateMovies.add(movieId);
                    }
                }
            }
        }

        List<Recommendation> recommendations = new ArrayList<>();
        double targetMean = userMeans.getOrDefault(userId, 0.0);

        for (int movieId : candidateMovies) {
            double numerator = 0;
            double denominator = 0;

            for (Map.Entry<Integer, Double> neighbor : neighbors) {
                int neighborId = neighbor.getKey();
                double sim = neighbor.getValue();

                Map<Integer, Float> neighborRatings = userRatingsMap.get(neighborId);
                if (neighborRatings != null && neighborRatings.containsKey(movieId)) {
                    float neighborRating = neighborRatings.get(movieId);
                    double neighborMean = userMeans.getOrDefault(neighborId, 0.0);

                    if (metric == SimilarityMetric.PEARSON) {
                        numerator += sim * (neighborRating - neighborMean);
                    } else {
                        numerator += sim * neighborRating;
                    }
                    denominator += Math.abs(sim);
                }
            }

            if (denominator > 0) {
                double predictedRating;
                if (metric == SimilarityMetric.PEARSON) {
                    predictedRating = targetMean + numerator / denominator;
                } else {
                    predictedRating = numerator / denominator;
                }

                predictedRating = Math.max(0.5, Math.min(5.0, predictedRating));
                recommendations.add(new Recommendation(movieId, (float) predictedRating));
            }
        }

        recommendations.sort((a, b) -> {
            int cmp = Float.compare(b.getRating(), a.getRating());
            if (cmp != 0) return cmp;
            return Integer.compare(a.getMovieId(), b.getMovieId());
        });

        return recommendations.subList(0, Math.min(k, recommendations.size()));
    }

    /**
     * Compute similarity between the target user and all other users.
     *
     * @return list of (userId, similarity) pairs
     */
    private List<Map.Entry<Integer, Double>> computeAllSimilarities(int targetUserId) {
        Map<Integer, Float> targetRatings = userRatingsMap.get(targetUserId);
        List<Map.Entry<Integer, Double>> similarities = new ArrayList<>();

        for (int otherUserId : allUserIds) {
            if (otherUserId == targetUserId) continue;

            Map<Integer, Float> otherRatings = userRatingsMap.get(otherUserId);
            double sim = computeSimilarity(targetRatings, otherRatings, targetUserId, otherUserId);

            if (!Double.isNaN(sim) && sim != 0) {
                similarities.add(Map.entry(otherUserId, sim));
            }
        }

        return similarities;
    }

    /**
     * Compute similarity between two users based on their co-rated items.
     */
    private double computeSimilarity(Map<Integer, Float> user1Ratings,
                                     Map<Integer, Float> user2Ratings,
                                     int user1Id, int user2Id) {
        Set<Integer> commonItems = new HashSet<>(user1Ratings.keySet());
        commonItems.retainAll(user2Ratings.keySet());

        if (commonItems.isEmpty()) {
            return 0.0;
        }

        if (metric == SimilarityMetric.COSINE) {
            return computeCosineSimilarity(user1Ratings, user2Ratings, commonItems);
        } else {
            return computePearsonCorrelation(user1Ratings, user2Ratings, commonItems, user1Id, user2Id);
        }
    }

    /**
     * Cosine similarity between two users on their co-rated items.
     *
     * sim(u, v) = Σ(r(u,i) * r(v,i)) / (sqrt(Σ r(u,i)^2) * sqrt(Σ r(v,i)^2))
     */
    private double computeCosineSimilarity(Map<Integer, Float> user1Ratings,
                                           Map<Integer, Float> user2Ratings,
                                           Set<Integer> commonItems) {
        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for (int itemId : commonItems) {
            double r1 = user1Ratings.get(itemId);
            double r2 = user2Ratings.get(itemId);
            dotProduct += r1 * r2;
            norm1 += r1 * r1;
            norm2 += r2 * r2;
        }

        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0) return 0;

        return dotProduct / denominator;
    }

    /**
     * Pearson correlation between two users on their co-rated items.
     *
     * sim(u, v) = Σ((r(u,i) - mean_u) * (r(v,i) - mean_v)) /
     *             (sqrt(Σ(r(u,i) - mean_u)^2) * sqrt(Σ(r(v,i) - mean_v)^2))
     */
    private double computePearsonCorrelation(Map<Integer, Float> user1Ratings,
                                             Map<Integer, Float> user2Ratings,
                                             Set<Integer> commonItems,
                                             int user1Id, int user2Id) {
        double mean1 = userMeans.getOrDefault(user1Id, 0.0);
        double mean2 = userMeans.getOrDefault(user2Id, 0.0);

        double numerator = 0;
        double denom1 = 0;
        double denom2 = 0;

        for (int itemId : commonItems) {
            double diff1 = user1Ratings.get(itemId) - mean1;
            double diff2 = user2Ratings.get(itemId) - mean2;
            numerator += diff1 * diff2;
            denom1 += diff1 * diff1;
            denom2 += diff2 * diff2;
        }

        double denominator = Math.sqrt(denom1) * Math.sqrt(denom2);
        if (denominator == 0) return 0;

        return numerator / denominator;
    }

    /**
     * Get the number of neighbors configured.
     */
    public int getNumNeighbors() {
        return numNeighbors;
    }

    /**
     * Get the similarity metric configured.
     */
    public SimilarityMetric getMetric() {
        return metric;
    }
}