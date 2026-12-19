package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.model.Recipe;
import org.junit.Before;
import org.junit.Test;

public class RecipeRepositoryObserverTest {

    /** Simple listener that counts how often it was called. */
    private static class CountingListener implements RecipeListener {
        private int count;

        @Override
        public void onRecipesChanged() {
            count++;
        }
    }

    private RecipeRepository repo;
    private CountingListener listener;

    private Recipe recipe(int id) {
        return new Recipe(id, 10, "Recipe " + id, 2);
    }

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        repo.reset();
        listener = new CountingListener();
        repo.addListener(listener);
    }

    @Test
    public void add_newRecipe_notifiesListener() {
        repo.add(recipe(1));
        assertEquals(1, listener.count);
    }

    @Test
    public void remove_existingRecipe_notifiesListener() {
        repo.add(recipe(1));
        repo.remove(1);
        assertEquals(2, listener.count);
    }

    @Test
    public void remove_unknownRecipe_doesNotNotify() {
        repo.remove(42);
        assertEquals(0, listener.count);
    }

    @Test
    public void add_duplicateId_doesNotNotify() {
        repo.add(recipe(1));
        assertThrows(IllegalArgumentException.class, () -> repo.add(recipe(1)));
        assertEquals(1, listener.count);
    }

    @Test
    public void removeListener_thenAdd_doesNotNotify() {
        repo.removeListener(listener);
        repo.add(recipe(1));
        assertEquals(0, listener.count);
    }

    @Test
    public void add_twoListeners_bothAreNotified() {
        CountingListener second = new CountingListener();
        repo.addListener(second);
        repo.add(recipe(1));
        assertEquals(1, listener.count);
        assertEquals(1, second.count);
    }

    @Test
    public void add_failingListener_doesNotStopOthers() {
        repo.reset();
        repo.addListener(() -> {
            throw new IllegalStateException("boom");
        });
        repo.addListener(listener);
        repo.add(recipe(1));
        assertEquals(1, listener.count);
    }

    @Test
    public void notifyChanged_calledDirectly_notifiesListeners() {
        repo.notifyChanged();
        assertEquals(1, listener.count);
    }
}
