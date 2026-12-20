package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.List;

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
        this.repository = repository;
    }

    /**
     * Searches published recipes by title or ingredient and filters by category.
     *
     * @param query      text to look for, null or blank means everything
     * @param categoryId wanted category, ALL_CATEGORIES for any
     * @return matching published recipes, sorted by title
     */
    public List<Recipe> searchRecipes(String query, int categoryId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Returns one published recipe.
     *
     * @param recipeId the recipe id
     * @return the recipe
     */
    public Recipe getRecipe(int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Returns all recipes of one author in every status.
     *
     * @param userId id of the author
     * @return the author's recipes, sorted by id
     */
    public List<Recipe> getMyRecipes(int userId) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}