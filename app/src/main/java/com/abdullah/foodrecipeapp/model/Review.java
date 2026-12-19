package com.abdullah.foodrecipeapp.model;

/** A star rating (1 to 5) with a comment, written by one user for one recipe. */
public class Review {

    /** Lowest allowed rating. */
    public static final int MIN_STARS = 1;
    /** Highest allowed rating. */
    public static final int MAX_STARS = 5;

    private final int userId;
    private final int stars;
    private final String comment;

    /**
     * Creates a review.
     *
     * @param userId  id of the author
     * @param stars   rating from 1 to 5
     * @param comment review text
     */
    public Review(int userId, int stars, String comment) {
        // precondition
        if (stars < MIN_STARS || stars > MAX_STARS) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }
        this.userId = userId;
        this.stars = stars;
        this.comment = comment == null ? "" : comment;
        // invariant
        assert this.stars >= MIN_STARS && this.stars <= MAX_STARS;
    }

    /** @return id of the author */
    public int getUserId() {
        return userId;
    }

    /** @return the rating */
    public int getStars() {
        return stars;
    }

    /** @return the comment */
    public String getComment() {
        return comment;
    }
}