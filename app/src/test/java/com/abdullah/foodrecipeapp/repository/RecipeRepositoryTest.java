package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.model.Recipe;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertNotEquals;

public class RecipeRepositoryTest {

    private RecipeRepository repo;

    private Recipe recipe(int id) {
        return new Recipe(id, 10, "Recipe " + id, 2);
    }

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        repo.reset();
    }
    @Test
    public void nextId_calledTwice_returnsDifferentIds() {
        assertNotEquals(repo.nextId(), repo.nextId());
    }

    @Test
    public void nextId_afterAddingRecipeWithHighId_returnsHigherId() {
        repo.add(recipe(50));
        assertTrue(repo.nextId() > 50);
    }

    @Test
    public void getInstance_calledTwice_returnsSameObject() {
        assertSame(repo, RecipeRepository.getInstance());
    }

    @Test
    public void add_newRecipe_canBeFoundById() {
        repo.add(recipe(1));
        assertTrue(repo.findById(1).isPresent());
    }

    @Test
    public void findById_unknownId_returnsEmpty() {
        assertFalse(repo.findById(99).isPresent());
    }

    @Test
    public void add_duplicateId_throwsException() {
        repo.add(recipe(1));
        assertThrows(IllegalArgumentException.class, () -> repo.add(recipe(1)));
    }

    @Test
    public void add_null_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
    }

    @Test
    public void getAll_twoRecipes_returnsBoth() {
        repo.add(recipe(1));
        repo.add(recipe(2));
        assertEquals(2, repo.getAll().size());
    }

    @Test
    public void getAll_changingReturnedList_doesNotAffectRepository() {
        repo.add(recipe(1));
        List<Recipe> copy = repo.getAll();
        copy.clear();
        assertEquals(1, repo.getAll().size());
    }

    @Test
    public void remove_existingRecipe_returnsTrueAndRemovesIt() {
        repo.add(recipe(1));
        assertTrue(repo.remove(1));
        assertFalse(repo.findById(1).isPresent());
    }

    @Test
    public void remove_unknownRecipe_returnsFalse() {
        assertFalse(repo.remove(42));
    }
}