package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/** Lets registered users save recipes to their favorites. */
public class FavoritesController {

    private static final Logger LOGGER = Logger.getLogger(FavoritesController.class.getName());

    private final RecipeController recipes;
    private final RecipeRepository repository;

    /**
     * Creates the controller.
     *
     * @param recipes    used to find published recipes, not null
     * @param repository the recipe store, used to tell the screens about changes, not null
     */
    public FavoritesController(RecipeController recipes, RecipeRepository repository) {
        if (recipes == null || repository == null) {
            throw new IllegalArgumentException("Recipe controller and repository are required");
        }
        this.recipes = recipes;
        this.repository = repository;
    }

    /**
     * Adds a recipe to the favorites, or removes it if it is already a favorite.
     * Only published recipes can be added; any recipe can be removed.
     *
     * @param user     a registered user
     * @param recipeId id of the recipe
     * @return true if the recipe is a favorite now
     * @throws NotAuthorizedException if the user is not a registered user
     */
    public synchronized boolean toggleFavorite(User user, int recipeId) {
        RegisteredUser registered = requireRegistered(user);
        boolean nowFavorite;
        if (registered.isFavorite(recipeId)) {
            registered.removeFavorite(recipeId);
            nowFavorite = false;
        } else {
            recipes.getRecipe(recipeId);
            registered.addFavorite(recipeId);
            nowFavorite = true;
        }
        repository.notifyChanged();
        LOGGER.log(Level.INFO, "User {0} changed favorite {1}",
                new Object[] {registered.getUserId(), recipeId});
        return nowFavorite;
    }

    /**
     * Tells whether a recipe is a favorite of the user.
     *
     * @param user     the user, may be null
     * @param recipeId id of the recipe
     * @return true if the user is registered and saved the recipe
     */
    public boolean isFavorite(User user, int recipeId) {
        return user instanceof RegisteredUser && ((RegisteredUser) user).isFavorite(recipeId);
    }

    /**
     * Lists the published favorites of a user.
     *
     * @param user a registered user
     * @return the favorite recipes, sorted by title
     * @throws NotAuthorizedException if the user is not a registered user
     */
    public List<Recipe> getFavorites(User user) {
        RegisteredUser registered = requireRegistered(user);
        return registered.getFavoriteRecipeIds().stream()
                .map(repository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(r -> r.getStatus() == RecipeStatus.PUBLISHED)
                .sorted(Comparator.comparing((Recipe r) -> r.getTitle().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());
    }

    private RegisteredUser requireRegistered(User user) {
        if (!(user instanceof RegisteredUser)) {
            LOGGER.log(Level.WARNING, "Favorites refused for a user without the registered role");
            throw new NotAuthorizedException("Only registered users have favorites");
        }
        return (RegisteredUser) user;
    }
}
