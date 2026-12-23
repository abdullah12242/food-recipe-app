package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.List;

/** Lets registered users save recipes to their favorites. */
public class FavoritesController {

    /**
     * Creates the controller.
     *
     * @param recipes    used to find published recipes, not null
     * @param repository the recipe store, used to tell the screens about changes, not null
     */
    public FavoritesController(RecipeController recipes, RecipeRepository repository) {
    }

    /**
     * Adds a recipe to the favorites, or removes it if it is already a favorite.
     *
     * @param user     a registered user
     * @param recipeId id of the recipe
     * @return true if the recipe is a favorite now
     */
    public boolean toggleFavorite(User user, int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Tells whether a recipe is a favorite of the user.
     *
     * @param user     the user, may be null
     * @param recipeId id of the recipe
     * @return true if the user is registered and saved the recipe
     */
    public boolean isFavorite(User user, int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Lists the published favorites of a user.
     *
     * @param user a registered user
     * @return the favorite recipes, sorted by title
     */
    public List<Recipe> getFavorites(User user) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
