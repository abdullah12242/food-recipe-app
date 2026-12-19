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
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Removes a recipe.
     *
     * @param recipeId id of the recipe
     * @return true if a recipe was removed
     */
    public boolean remove(int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Looks a recipe up by id.
     *
     * @param recipeId id of the recipe
     * @return the recipe, or empty if there is none
     */
    public Optional<Recipe> findById(int recipeId) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @return a copy of the list of all recipes */
    public List<Recipe> getAll() {
        throw new UnsupportedOperationException("not implemented yet");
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
