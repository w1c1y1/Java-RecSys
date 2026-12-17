package evaluation;

import recommender.*;
import java.util.*;

public class Dataset {
    private final List<Rating> train;
    private final List<Rating> test;

    public final Map<Integer, Integer> userToIndex, movieToIndex;

    public static Dataset split(List<Rating> rows) {
        List<Rating> train = new ArrayList<>(), test = new ArrayList<>();
        Map<Integer, Integer> counts = new HashMap<>();
        for (Rating r : rows) {
            int n = counts.merge(r.getUserId(), 1, Integer::sum);
            (n % 5 == 0 ? test : train).add(r);
        }
        return new Dataset(train, test);
    }

    private static Map<Integer, Integer> index(Set<Integer> ids) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int id : ids) map.put(id, map.size());
        return Collections.unmodifiableMap(map);
    }

    public Dataset(List<Rating> train, List<Rating> test) {
        this.train = new ArrayList<>(train);
        this.test = new ArrayList<>(test);
        Set<Integer> users = new TreeSet<>(), items = new TreeSet<>();
        for (List<Rating> part : List.of(train, test))
            for (Rating r : part) {
                users.add(r.getUserId());
                items.add(r.getMovieId());
            }
        userToIndex = index(users);
        movieToIndex = index(items);
    }

    public List<Rating> getTrain() {
        return Collections.unmodifiableList(train);
    }

    public List<Rating> getTest() {
        return Collections.unmodifiableList(test);
    }
}