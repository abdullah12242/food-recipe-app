package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.Review;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Handles ratings and reviews of recipes. */
public class ReviewController {

    private static final Logger LOGGER = Logger.getLogger(ReviewController.class.getName());

    private final RecipeRepository repository;
    private final RecipeController recipes;

    /**
     * Creates the controller.
     *
     * @param repository the recipe store, not null
     * @param recipes    used to find published recipes, not null
     */
    public ReviewController(RecipeRepository repository, RecipeController recipes) {
        if (repository == null || recipes == null) {
            throw new IllegalArgumentException("Repository and recipe controller are required");
        }
        this.repository = repository;
        this.recipes = recipes;
    }

    /**
     * Adds a review to a published recipe and tells the screens to refresh.
     *
     * @param userId   id of the author of the review
     * @param recipeId id of the recipe
     * @param stars    rating from 1 to 5
     * @param text     comment, may be empty
     * @return the new review
     */
    public synchronized Review addReview(int userId, int recipeId, int stars, String text) {
        Recipe recipe = recipes.getRecipe(recipeId);
        Review review = new Review(userId, stars, text);
        recipe.addReview(review);
        repository.notifyChanged();
        LOGGER.log(Level.INFO, "User {0} reviewed recipe {1}", new Object[] {userId, recipeId});
        return review;
    }

    /**
     * Tells whether a user has already reviewed a recipe.
     *
     * @param userId   id of the user
     * @param recipeId id of the recipe
     * @return true if the user already wrote a review
     */
    public boolean hasReviewed(int userId, int recipeId) {
        return recipes.getRecipe(recipeId).getReviews().stream()
                .anyMatch(r -> r.getUserId() == userId);
    }
}