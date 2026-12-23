package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import java.util.logging.Level;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.model.UserFactory;
import java.util.logging.Logger;


/** Searches and reads recipes for the screens. */
public class RecipeController {

    /** Category id that means "all categories". */
    public static final int ALL_CATEGORIES = 0;

    private final RecipeRepository repository;

    /**
     * Creates the controller.
     *
     * @param repository the recipe store, not null
     */
    public RecipeController(RecipeRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository must not be null");
        }
        this.repository = repository;
    }
    /**
     * Returns a recipe for one viewer. Published recipes are visible to everyone;
     * other recipes only to their author and to administrators.
     *
     * @param user     the viewer, may be null for a guest
     * @param recipeId the recipe id
     * @return the recipe
     * @throws RecipeNotFoundException if it does not exist or the viewer may not see it
     */
    public Recipe getRecipeFor(User user, int recipeId) {
        Recipe recipe = repository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException("No recipe with id " + recipeId));
        if (recipe.getStatus() == RecipeStatus.PUBLISHED) {
            return recipe;
        }
        boolean isAuthor = user != null && recipe.getAuthorId() == user.getUserId();
        boolean isAdmin = user != null && UserFactory.ROLE_ADMIN.equals(user.getRole());
        if (isAuthor || isAdmin) {
            return recipe;
        }
        throw new RecipeNotFoundException("No recipe with id " + recipeId);
    }
    /** @return a new unused recipe id for a recipe that is being written */
    public int nextRecipeId() {
        return repository.nextId();
    }

    /**
     * Submits a draft recipe for review: it becomes PENDING_REVIEW and is stored.
     *
     * @param userId id of the user who submits, must be the author
     * @param recipe the draft recipe, not null
     * @return the submitted recipe
     * @throws NotAuthorizedException if the user is not the author
     */
    public synchronized Recipe submitRecipe(int userId, Recipe recipe) {
        // preconditions
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe must not be null");
        }
        if (recipe.getAuthorId() != userId) {
            LOGGER.log(Level.WARNING, "User {0} tried to submit a recipe of another user", userId);
            throw new NotAuthorizedException("You can only submit your own recipes");
        }
        if (repository.findById(recipe.getRecipeId()).isPresent()) {
            throw new IllegalArgumentException("Recipe id already exists: " + recipe.getRecipeId());
        }

        recipe.submit();
        repository.add(recipe);
        LOGGER.log(Level.INFO, "User {0} submitted recipe {1}",
                new Object[] {userId, recipe.getRecipeId()});

        // postcondition
        assert repository.findById(recipe.getRecipeId()).isPresent();
        return recipe;
    }

    /**
     * Searches published recipes by title or ingredient and filters by category.
     *
     * @param query      text to look for, null or blank means everything
     * @param categoryId wanted category, ALL_CATEGORIES for any
     * @return matching published recipes, sorted by title
     */
    public List<Recipe> searchRecipes(String query, int categoryId) {
        // precondition
        if (categoryId < 0) {
            throw new IllegalArgumentException("Category id must not be negative");
        }
        String wanted = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);

        List<Recipe> result = repository.getAll().stream()
                .filter(r -> r.getStatus() == RecipeStatus.PUBLISHED)
                .filter(r -> categoryId == ALL_CATEGORIES || r.getCategoryId() == categoryId)
                .filter(r -> matches(r, wanted))
                .sorted(Comparator.comparing((Recipe r) -> r.getTitle().toLowerCase(Locale.ROOT)))
                .collect(Collectors.toList());

        // postcondition
        assert result.stream().allMatch(r -> r.getStatus() == RecipeStatus.PUBLISHED);
        return result;
    }

    /**
     * Returns one published recipe.
     *
     * @param recipeId the recipe id
     * @return the recipe
     * @throws RecipeNotFoundException if there is no published recipe with this id
     */
    public Recipe getRecipe(int recipeId) {
        return repository.findById(recipeId)
                .filter(r -> r.getStatus() == RecipeStatus.PUBLISHED)
                .orElseThrow(() -> new RecipeNotFoundException(
                        "No published recipe with id " + recipeId));
    }

    /**
     * Returns all recipes of one author in every status.
     *
     * @param userId id of the author
     * @return the author's recipes, sorted by id
     */
    public List<Recipe> getMyRecipes(int userId) {
        return repository.getAll().stream()
                .filter(r -> r.getAuthorId() == userId)
                .sorted(Comparator.comparingInt(Recipe::getRecipeId))
                .collect(Collectors.toList());
    }
    private static final Logger LOGGER = Logger.getLogger(RecipeController.class.getName());

    private static boolean matches(Recipe recipe, String wanted) {
        if (wanted.isEmpty()) {
            return true;
        }
        if (recipe.getTitle().toLowerCase(Locale.ROOT).contains(wanted)) {
            return true;
        }
        return recipe.getIngredients().stream()
                .anyMatch(i -> i.getName().toLowerCase(Locale.ROOT).contains(wanted));
    }
}