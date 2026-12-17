public enum Algorithm {

    TOP_POPULAR("Top Popular"),
    SVD("Singular value decomposition (SVD)"),
    USER_BASED_CF("User-based collaborative filtering");

    private final String title;

    Algorithm(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}