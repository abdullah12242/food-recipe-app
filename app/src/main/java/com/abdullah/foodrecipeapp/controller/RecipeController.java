package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;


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
    /** @return a new unused recipe id for a recipe that is being written */
    public int nextRecipeId() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Submits a draft recipe for review: it becomes PENDING_REVIEW and is stored.
     *
     * @param userId id of the user who submits, must be the author
     * @param recipe the draft recipe, not null
     * @return the submitted recipe
     */
    public Recipe submitRecipe(int userId, Recipe recipe) {
        throw new UnsupportedOperationException("not implemented yet");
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