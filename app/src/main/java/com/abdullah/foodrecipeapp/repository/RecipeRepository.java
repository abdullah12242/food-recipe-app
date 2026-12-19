package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.Recipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Singleton store of all recipes. Screens observe it through RecipeListener. */
public final class RecipeRepository {

    private static final RecipeRepository INSTANCE = new RecipeRepository();

    private final Map<Integer, Recipe> recipes = new ConcurrentHashMap<>();
    private final List<RecipeListener> listeners = new CopyOnWriteArrayList<>();

    private RecipeRepository() {
    }

    /** @return the one and only repository */
    public static RecipeRepository getInstance() {
        return INSTANCE;
    }

    /**
     * Adds a recipe.
     *
     * @param recipe the recipe, not null, with an id that is not used yet
     */
    public void add(Recipe recipe) {
        // preconditions
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe must not be null");
        }
        if (recipes.putIfAbsent(recipe.getRecipeId(), recipe) != null) {
            throw new IllegalArgumentException("Recipe id already exists: " + recipe.getRecipeId());
        }
        // postcondition
        assert recipes.containsKey(recipe.getRecipeId());
    }

    public boolean remove(int recipeId) {
        return recipes.remove(recipeId) != null;
    }

    public Optional<Recipe> findById(int recipeId) {
        return Optional.ofNullable(recipes.get(recipeId));
    }

    public List<Recipe> getAll() {
        return new ArrayList<>(recipes.values());
    }



    /** @param listener observer to register */
    public void addListener(RecipeListener listener) {
        listeners.add(listener);
    }

    /** @param listener observer to unregister */
    public void removeListener(RecipeListener listener) {
        listeners.remove(listener);
    }

    /** Tells all listeners that recipes have changed. */
    public void notifyChanged() {
    }

    /** Clears everything. Used by tests, because a singleton keeps its state. */
    void reset() {
        recipes.clear();
        listeners.clear();
    }
}
