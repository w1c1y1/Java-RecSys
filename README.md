```mermaid
classDiagram
    class Recommendation {
        int movieId
        float rating
    }

    class Movie {
        +int movieId
        +String title
        +Set~String~ genres
    }

    class Rating {
        +int userId
        +int movieId
        +float value
    }

    class Dataset {
        List<Rating> train
        List<Rating> test
    }

    class Recommender {
        <<Interface>>
        +recommend(userId: int, k: int) List~Recommendation~
    }
    
    class RatingRepository {
        <<Interface>>
        +findByUser(userId: int) List~Rating~
        +findByItem(movieId: int) List~Rating~
        +findAll() List~Rating~
    }

    class src.main.java.UserBasedCF {
        +recommend(userId: int, k: int) List~Recommendation~
    }
    
    class SVDRecommender {
        +train(ratings: List~Rating~) void
        +recommend(userId: int, k: int) List~Recommendation~
    }
    
    class TwoTowerRecommender {
        +recommend(userId: int, k: int) List~Recommendation~
    }

    class Parser {
        +parseRatings(path: Path) List~Rating~
        +parseMovies(path: Path) List~Movie~
    }

    class src.main.java.Evaluation {
        +evaluate(rec: Recommender, dataset: Dataset, k: int) EvaluationResult
    }

    class Service {
        +getRecommendations(userId: int, k: int, type: String) List~Recommendation~
    }

    
    style Movie   fill:#E9E5C2,stroke:#6B7B2E,color:#2F3A0F,stroke-width:2px
    style Rating  fill:#E9E5C2,stroke:#6B7B2E,color:#2F3A0F,stroke-width:2px
    style Service fill:#E9E5C2,stroke:#6B7B2E,color:#2F3A0F,stroke-width:2px
    style Parser  fill:#E9E5C2,stroke:#6B7B2E,color:#2F3A0F,stroke-width:2px

    style Recommendation      fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style Dataset             fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style Recommender         fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style RatingRepository    fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style src.main.java.UserBasedCF         fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style SVDRecommender      fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style TwoTowerRecommender fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px
    style src.main.java.Evaluation          fill:#F0DADF,stroke:#7B1E3A,color:#3D0A1A,stroke-width:2px


    src.main.java.UserBasedCF ..|> Recommender
    SVDRecommender ..|> Recommender
    TwoTowerRecommender ..|> Recommender

    Parser ..> Rating : creates
    Parser ..> Movie : creates
    
    Parser --> RatingRepository : fills

    src.main.java.UserBasedCF ..> RatingRepository : uses
    SVDRecommender ..> RatingRepository : uses
    TwoTowerRecommender ..> RatingRepository : uses

    src.main.java.Evaluation ..> Recommender : uses

    Service ..> Recommender : uses
    Service ..> RatingRepository : uses
    src.main.java.Evaluation ..> Dataset: uses
    Recommender ..> Recommendation: returns
```

## Build

The Gradle modules follow the current source layout:

- `recsys-common`: shared recommendation and movie/rating types
- `recsys-data`: rating repository API; depends on `recsys-common`
- `recsys-algorithms`: recommender algorithms; depends on both modules

Run `./gradlew build` from the repository root. `Evaluation.java` is excluded
from compilation until the `Dataset` and `InMemoryRatingRepository` types shown
in its references are added.