package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.model.UserFactory;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import com.abdullah.foodrecipeapp.service.NotificationService;

/** Lets administrators review pending recipes. Every method checks the administrator role. */
public class AdminController {

    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    private final RecipeRepository repository;
    private final AuthController auth;
    private final NotificationService notifications;

    /**
     * Creates the controller.
     *
     * @param repository the recipe store, not null
     * @param auth       used for the role check, not null
     */
    public AdminController(RecipeRepository repository, AuthController auth,
                           NotificationService notifications) {
        if (repository == null || auth == null) {
            throw new IllegalArgumentException("Repository and auth controller are required");
        }
        this.repository = repository;
        this.auth = auth;
        this.notifications = notifications;
    }

    /**
     * Lists the recipes that wait for a decision.
     *
     * @param admin the user who asks, must be an administrator
     * @return recipes in PENDING_REVIEW, sorted by id
     * @throws NotAuthorizedException if the user is not an administrator
     */
    public List<Recipe> getPendingRecipes(User admin) {
        requireAdmin(admin);
        return repository.getAll().stream()
                .filter(r -> r.getStatus() == RecipeStatus.PENDING_REVIEW)
                .sorted(Comparator.comparingInt(Recipe::getRecipeId))
                .collect(Collectors.toList());
    }

    /**
     * Approves a pending recipe, which publishes it, and tells the screens to refresh.
     *
     * @param admin    the user who decides, must be an administrator
     * @param recipeId id of the recipe
     * @return the published recipe
     * @throws NotAuthorizedException if the user is not an administrator
     * @throws RecipeNotFoundException if the recipe does not exist
     */
    public synchronized Recipe approveRecipe(User admin, int recipeId) {
        requireAdmin(admin);
        Recipe recipe = find(recipeId);
        recipe.approve();
        repository.notifyChanged();
        LOGGER.log(Level.INFO, "Admin {0} approved recipe {1}",
                new Object[] {admin.getUserId(), recipeId});
        return recipe;
    }

    /**
     * Rejects a pending recipe with a reason and tells the screens to refresh.
     *
     * @param admin    the user who decides, must be an administrator
     * @param recipeId id of the recipe
     * @param reason   why it is rejected, not blank
     * @return the rejected recipe
     * @throws NotAuthorizedException if the user is not an administrator
     * @throws RecipeNotFoundException if the recipe does not exist
     */
    public synchronized Recipe rejectRecipe(User admin, int recipeId, String reason) {
        requireAdmin(admin);
        Recipe recipe = find(recipeId);
        recipe.reject(reason);
        repository.notifyChanged();
        LOGGER.log(Level.INFO, "Admin {0} rejected recipe {1}",
                new Object[] {admin.getUserId(), recipeId});
        return recipe;
    }

    private void requireAdmin(User user) {
        if (!auth.authorize(user, UserFactory.ROLE_ADMIN)) {
            LOGGER.log(Level.WARNING, "Administrator action refused");
            throw new NotAuthorizedException("Administrator role required");
        }
    }

    private Recipe find(int recipeId) {
        return repository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException("No recipe with id " + recipeId));
    }
}