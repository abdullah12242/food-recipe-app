package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.List;

/** Lets administrators review pending recipes. Every method checks the administrator role. */
public class AdminController {

    private final RecipeRepository repository;
    private final AuthController auth;

    /**
     * Creates the controller.
     *
     * @param repository the recipe store, not null
     * @param auth       used for the role check, not null
     */
    public AdminController(RecipeRepository repository, AuthController auth) {
        this.repository = repository;
        this.auth = auth;
    }

    /**
     * Lists the recipes that wait for a decision.
     *
     * @param admin the user who asks, must be an administrator
     * @return recipes in PENDING_REVIEW, sorted by id
     */
    public List<Recipe> getPendingRecipes(User admin) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Approves a pending recipe, which publishes it.
     *
     * @param admin    the user who decides, must be an administrator
     * @param recipeId id of the recipe
     * @return the published recipe
     */
    public Recipe approveRecipe(User admin, int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Rejects a pending recipe with a reason.
     *
     * @param admin    the user who decides, must be an administrator
     * @param recipeId id of the recipe
     * @param reason   why it is rejected, not blank
     * @return the rejected recipe
     */
    public Recipe rejectRecipe(User admin, int recipeId, String reason) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}