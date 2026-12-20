package com.abdullah.foodrecipeapp.model;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.abdullah.foodrecipeapp.exception.DuplicateReviewException;

/** A recipe with ingredients and steps. */
public class Recipe {

    private final int recipeId;
    private int categoryId;
    private final int authorId;
    private final String title;
    private final int servings;
    private RecipeState state = new DraftState();
    private String rejectionReason = "";
    private final List<Ingredient> ingredients = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();
    private final List<RecipeStep> steps = new ArrayList<>();

    /**
     * Creates a draft recipe.
     *
     * @param recipeId unique id
     * @param authorId id of the author
     * @param title    recipe title, not blank
     * @param servings number of servings, greater than 0
     */
    public Recipe(int recipeId, int authorId, String title, int servings) {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidRecipeException("Title must not be empty");
        }
        if (servings <= 0) {
            throw new InvalidRecipeException("Servings must be greater than 0");
        }
        this.recipeId = recipeId;
        this.authorId = authorId;
        this.title = title;
        this.servings = servings;
    }
    /**
     * Restores a saved status when a recipe is loaded from storage.
     * Normal code must use the status methods instead of this one.
     *
     * @param savedStatus the status that was saved, not null
     */
    public void restoreStatus(RecipeStatus savedStatus) {
        if (savedStatus == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        this.state = RecipeState.of(savedStatus);
    }
    /**
     * Restores a saved rejection reason when a recipe is loaded from storage.
     *
     * @param savedReason the saved reason, null is treated as empty
     */
    public void restoreRejectionReason(String savedReason) {
        this.rejectionReason = savedReason == null ? "" : savedReason;
    }

    /**
     * Scales all ingredients to a new number of servings.
     *
     * @param newServings wanted servings, greater than 0
     * @return scaled copies of the ingredients
     */
    public List<Ingredient> scaleServings(int newServings) {
        // precondition
        if (newServings <= 0) {
            throw new IllegalArgumentException("Servings must be > 0");
        }
        double factor = (double) newServings / servings;
        List<Ingredient> scaled = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            scaled.add(ingredient.getScaled(factor));
        }
        // postcondition
        assert scaled.size() == ingredients.size();
        return scaled;
    }
    /**
     * Adds a review. One user may review a recipe only once.
     *
     * @param review the review to add
     */
    public void addReview(Review review) {
        for (Review existing : reviews) {
            if (existing.getUserId() == review.getUserId()) {
                throw new DuplicateReviewException("User already reviewed this recipe");
            }
        }
        int before = reviews.size();
        reviews.add(review);
        // postcondition
        assert reviews.size() == before + 1;
    }

    /** @return average rating, 0 if there are no reviews */
    public double getAvgRating() {
        return reviews.stream().mapToInt(Review::getStars).average().orElse(0.0);
    }

    /** @return read-only list of reviews */
    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    /** @param ingredient ingredient to add */
    public void addIngredient(Ingredient ingredient) {
        ingredients.add(ingredient);
    }

    /** @param step step to add */
    public void addStep(RecipeStep step) {
        steps.add(step);
    }

    /** @return the recipe id */
    public int getRecipeId() {
        return recipeId;
    }

    /** @return the author id */
    public int getAuthorId() {
        return authorId;
    }

    /** @return the title */
    public String getTitle() {
        return title;
    }

    /** @return the original number of servings */
    public int getServings() {
        return servings;
    }

    /** @return the current status */
    public RecipeStatus getStatus() {
        return state.getStatus();
    }
    /** Moves the recipe from DRAFT to PENDING_REVIEW. */
    /** Moves the recipe from DRAFT to PENDING_REVIEW. */
    public void submit() {
        state.submit(this);
        assert getStatus() == RecipeStatus.PENDING_REVIEW;
    }

    /** Moves the recipe from PENDING_REVIEW to PUBLISHED. */
    public void approve() {
        state.approve(this);
        assert getStatus() == RecipeStatus.PUBLISHED;
    }

    /**
     * Moves the recipe from PENDING_REVIEW to REJECTED.
     *
     * @param reason why it was rejected, not blank
     */
    public void reject(String reason) {
        // precondition from the state diagram: [reason not empty]
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("A rejection reason is required");
        }
        state.reject(this);
        rejectionReason = reason.trim();
        assert getStatus() == RecipeStatus.REJECTED;
    }

    /** Moves a REJECTED recipe back to DRAFT so the author can edit it. */
    public void reopen() {
        state.reopen(this);
        assert getStatus() == RecipeStatus.DRAFT;
    }

    /** Moves the recipe from PUBLISHED to ARCHIVED. */
    public void archive() {
        state.archive(this);
        assert getStatus() == RecipeStatus.ARCHIVED;
    }

    /** Moves the recipe from ARCHIVED back to PUBLISHED. */
    public void restore() {
        state.restore(this);
        assert getStatus() == RecipeStatus.PUBLISHED;
    }

    /** @return why the recipe was rejected, empty if it never was */
    public String getRejectionReason() {
        return rejectionReason;
    }

    /** @param newState the state the recipe moves to (used by the state classes only) */
    void setState(RecipeState newState) {
        this.state = newState;
    }


    /** @return the category id, 0 means no category */
    public int getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category of the recipe.
     *
     * @param categoryId category id, 0 for none, must not be negative
     */
    public void setCategoryId(int categoryId) {
        if (categoryId < 0) {
            throw new IllegalArgumentException("Category id must not be negative");
        }
        this.categoryId = categoryId;
    }

    /** @return read-only list of ingredients */
    public List<Ingredient> getIngredients() {
        return Collections.unmodifiableList(ingredients);
    }

    /** @return read-only list of steps */
    public List<RecipeStep> getSteps() {
        return Collections.unmodifiableList(steps);
    }
}