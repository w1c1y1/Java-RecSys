package algorithms;

import recommender.*;
import java.util.*;
import repository.*;
import java.util.stream.Collectors;



public class SVDRecommender implements Recommender{
    private final int DIM = 16;
    private final double STEP = 0.01, REG = 0.04;
    private final RatingRepository repository;
    private final double minimum;
    private final Map<Integer, Integer> users = new HashMap<>(), movies = new HashMap<>();
    private double[][] p, q;
    private double[] bu, bi;
    private double mean;

    public SVDRecommender(RatingRepository repository, double minimum) {
        this.repository = repository;
        this.minimum = minimum;
        train(repository.findAll());
    }

    private double[][] init(int size, Random random) {
        double[][] matrix = new double[size][DIM];
        for (double[] v : matrix)
            for (int j = 0; j < DIM; j++) v[j] = random.nextGaussian() * 0.1;
        return matrix;
    }

    public void train(List<Rating> ratings) {
        Random random = new Random(42);
        users.clear();
        movies.clear();
        int n = ratings.size();
        int[] u = new int[n], m = new int[n], order = new int[n];
        float[] y = new float[n];
        mean = 0;
        int i = 0;
        for (Rating row : ratings) {
            u[i] = users.computeIfAbsent(row.getUserId(), id -> users.size());
            m[i] = movies.computeIfAbsent(row.getMovieId(), id -> movies.size());
            y[i] = row.getValue();
            mean += y[i];
            order[i] = i;
            i++;
        }
        mean /= Math.max(1, n);
        p = init(users.size(), random);
        q = init(movies.size(), random);
        bu = new double[p.length];
        bi = new double[q.length];
        for (int epoch = 0; epoch < 10; epoch++) {
            for (int end = n - 1; end >= 0; end--) {
                int j = random.nextInt(end + 1);
                int row = order[j];
                order[j] = order[end];
                order[end] = row;
                int a = u[row], b = m[row];
                double error = y[row] - predict(a, b);
                bu[a] += STEP * (error - REG * bu[a]);
                bi[b] += STEP * (error - REG * bi[b]);
                for (int f = 0; f < DIM; f++) {
                    double x = p[a][f], z = q[b][f];
                    p[a][f] += STEP * (error * z - REG * x);
                    q[b][f] += STEP * (error * x - REG * z);
                }
            }
        }
    }

    private double predict(int u, int m) {
        double value = mean + bu[u] + bi[m];
        for (int j = 0; j < DIM; j++) value += p[u][j] * q[m][j];
        return value;
    }

    @Override
    public List<Recommendation> recommend(int userId, int k) {
        Integer u = users.get(userId);
        if (u == null) return new RecommendTopK(repository).recommend(userId, k);
        return Rank.top(repository, userId, k, movies.keySet(),
                id -> Math.max(minimum, Math.min(5, predict(u, movies.get(id)))));
    }
}
