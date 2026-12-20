package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.Review;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;

/** Handles ratings and reviews of recipes. */
public class ReviewController {

    private final RecipeRepository repository;
    private final RecipeController recipes;

    /**
     * Creates the controller.
     *
     * @param repository the recipe store, not null
     * @param recipes    used to find published recipes, not null
     */
    public ReviewController(RecipeRepository repository, RecipeController recipes) {
        this.repository = repository;
        this.recipes = recipes;
    }

    /**
     * Adds a review to a published recipe.
     *
     * @param userId   id of the author of the review
     * @param recipeId id of the recipe
     * @param stars    rating from 1 to 5
     * @param text     comment, may be empty
     * @return the new review
     */
    public Review addReview(int userId, int recipeId, int stars, String text) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Tells whether a user has already reviewed a recipe.
     *
     * @param userId   id of the user
     * @param recipeId id of the recipe
     * @return true if the user already wrote a review
     */
    public boolean hasReviewed(int userId, int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}