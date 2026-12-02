package evaluation;

import recommender.*;
import java.util.*;

public class Dataset {
    private final List<Rating> train;
    private final List<Rating> test;

    public Dataset(List<Rating> train, List<Rating> test) {
        this.train = new ArrayList<>(train);
        this.test = new ArrayList<>(test);
    }

    public List<Rating> getTrain() {
        return List(train);
    }

    public List<Rating> getTest() {
        return List(test);
    }
}