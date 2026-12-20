package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.Recipe;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Singleton store of all recipes. Screens observe it through RecipeListener. */
public final class RecipeRepository {

    private static final RecipeRepository INSTANCE = new RecipeRepository();
    private static final Logger LOGGER = Logger.getLogger(RecipeRepository.class.getName());

    private final Map<Integer, Recipe> recipes = new ConcurrentHashMap<>();
    private final List<RecipeListener> listeners = new CopyOnWriteArrayList<>();

    private RecipeRepository() {
    }

    /** @return the one and only repository */
    public static RecipeRepository getInstance() {
        return INSTANCE;
    }
    /** @return a new unused recipe id */
    public int nextId() {
        return lastId.incrementAndGet();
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
        lastId.accumulateAndGet(recipe.getRecipeId(), Math::max);
        // postcondition
        assert recipes.containsKey(recipe.getRecipeId());
        notifyChanged();
    }

    public boolean remove(int recipeId) {
        boolean removed = recipes.remove(recipeId) != null;
        if (removed) {
            notifyChanged();
        }
        return removed;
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
    private final AtomicInteger lastId = new AtomicInteger(0);

    /** Tells all listeners that recipes have changed. */
    public void notifyChanged() {
        for (RecipeListener listener : listeners) {
            try {
                listener.onRecipesChanged();
            } catch (RuntimeException e) {
                // one broken screen must not stop the others
                LOGGER.log(Level.WARNING, "A recipe listener failed", e);
            }
        }
    }

    /** Clears everything. Used by tests, because a singleton keeps its state. */
    void reset() {
        recipes.clear();
        listeners.clear();
    }
}
