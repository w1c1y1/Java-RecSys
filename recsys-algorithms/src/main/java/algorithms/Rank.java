package algorithms;

import recommender.*;
import repository.RatingRepository;
import java.util.*;
import java.util.function.IntToDoubleFunction;

final class Rank {

    static List<Recommendation> top(
            RatingRepository repo,
            int user,
            int k,
            Collection<Integer> ids,
            IntToDoubleFunction predict
    ) {
        Set<Integer> seen = new HashSet<>();

        for (Rating rating : repo.findByUser(user))
            seen.add(rating.getMovieId());

        List<Recommendation> results = new ArrayList<>();

        for (int id : ids) {
            if (seen.contains(id))
                continue;

            Movie movie = repo.getMovieById(id);

            if (movie != null)
                results.add(new Recommendation(
                        movie,
                        (float) predict.applyAsDouble(id)
                ));
        }

        results.sort(
                Comparator.comparingDouble(Recommendation::getRating)
                        .reversed()
                        .thenComparingInt(Recommendation::getMovieId)
        );

        return List.copyOf(
                results.subList(0, Math.min(k, results.size()))
        );
    }
}