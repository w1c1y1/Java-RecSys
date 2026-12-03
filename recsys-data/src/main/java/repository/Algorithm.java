public enum Algorithm {
    TOP_POPULAR("1", "Top Popular"),
    TWO_TOWER("2", "Two-tower model"),
    SVD("3", "Singular value decomposition (SVD)"),
    USER_BASED_CF("4", "User-based collaborative filtering");

    private final String input;
    private final String title;

    Algorithm(String input, String title) {
        this.input = input;
        this.title = title;
    }

    public static Algorithm fromInput(String input) {
        for (Algorithm algorithm : values())
            if (algorithm.input.equals(input))
                return algorithm;
        throw new IllegalArgumentException("Unknown algorithm: " + input + ".");
    }

    public static void printAll() {
        for (Algorithm algorithm : values())
            System.out.println("[" + algorithm.input + "] " + algorithm.title);
    }
}
