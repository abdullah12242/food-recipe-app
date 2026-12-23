package com.abdullah.foodrecipeapp.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Administrator;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class FavoritesControllerTest {

    private RecipeRepository repo;
    private FavoritesController favorites;
    private RegisteredUser ali;
    private RegisteredUser sara;
    private Administrator admin;
    private RecipeListener listener;
    private int notifications;

    private Recipe addRecipe(int id, String title, RecipeStatus status) {
        Recipe recipe = new RecipeBuilder(id, 10).title(title).servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
        recipe.restoreStatus(status);
        repo.add(recipe);
        return recipe;
    }

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        for (Recipe r : repo.getAll()) {
            repo.remove(r.getRecipeId());
        }
        favorites = new FavoritesController(new RecipeController(repo), repo);
        ali = new RegisteredUser(1, "Ali", "ali@mail.com", "h");
        sara = new RegisteredUser(2, "Sara", "sara@mail.com", "h");
        admin = new Administrator(3, "Admin", "admin@mail.com", "h");
        notifications = 0;
        listener = () -> notifications++;
        repo.addListener(listener);
    }

    @After
    public void tearDown() {
        repo.removeListener(listener);
    }

    @Test
    public void constructor_nullRecipeController_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new FavoritesController(null, repo));
    }

    @Test
    public void constructor_nullRepository_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new FavoritesController(new RecipeController(repo), null));
    }

    @Test
    public void toggleFavorite_publishedRecipe_addsAndReturnsTrue() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        assertTrue(favorites.toggleFavorite(ali, 1));
        assertTrue(ali.isFavorite(1));
    }

    @Test
    public void toggleFavorite_calledTwice_removesAndReturnsFalse() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        assertFalse(favorites.toggleFavorite(ali, 1));
        assertFalse(ali.isFavorite(1));
    }

    @Test
    public void toggleFavorite_draftRecipe_throwsRecipeNotFoundAndStoresNothing() {
        addRecipe(1, "Draft", RecipeStatus.DRAFT);
        assertThrows(RecipeNotFoundException.class, () -> favorites.toggleFavorite(ali, 1));
        assertFalse(ali.isFavorite(1));
    }

    @Test
    public void toggleFavorite_unknownRecipe_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class, () -> favorites.toggleFavorite(ali, 99));
    }

    @Test
    public void toggleFavorite_administrator_throwsNotAuthorizedException() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        assertThrows(NotAuthorizedException.class, () -> favorites.toggleFavorite(admin, 1));
    }

    @Test
    public void toggleFavorite_nullUser_throwsNotAuthorizedException() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        assertThrows(NotAuthorizedException.class, () -> favorites.toggleFavorite(null, 1));
    }

    @Test
    public void toggleFavorite_success_notifiesListeners() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        notifications = 0;
        favorites.toggleFavorite(ali, 1);
        assertEquals(1, notifications);
    }

    @Test
    public void toggleFavorite_failure_doesNotNotifyListeners() {
        notifications = 0;
        assertThrows(RecipeNotFoundException.class, () -> favorites.toggleFavorite(ali, 99));
        assertEquals(0, notifications);
    }

    @Test
    public void toggleFavorite_removingArchivedRecipe_isStillAllowed() {
        Recipe recipe = addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        recipe.archive();
        assertFalse(favorites.toggleFavorite(ali, 1));
        assertFalse(ali.isFavorite(1));
    }

    @Test
    public void toggleFavorite_twoUsers_haveSeparateFavorites() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        assertTrue(favorites.isFavorite(ali, 1));
        assertFalse(favorites.isFavorite(sara, 1));
    }

    @Test
    public void getFavorites_returnsOnlyFavoritesSortedByTitle() {
        addRecipe(1, "Zucchini soup", RecipeStatus.PUBLISHED);
        addRecipe(2, "apple pie", RecipeStatus.PUBLISHED);
        addRecipe(3, "Burger", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        favorites.toggleFavorite(ali, 2);
        List<Recipe> list = favorites.getFavorites(ali);
        assertEquals(2, list.size());
        assertEquals("apple pie", list.get(0).getTitle());
        assertEquals("Zucchini soup", list.get(1).getTitle());
    }

    @Test
    public void getFavorites_archivedRecipe_isHidden() {
        Recipe recipe = addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        recipe.archive();
        assertTrue(favorites.getFavorites(ali).isEmpty());
    }

    @Test
    public void getFavorites_noFavorites_returnsEmptyList() {
        assertTrue(favorites.getFavorites(ali).isEmpty());
    }

    @Test
    public void getFavorites_administrator_throwsNotAuthorizedException() {
        assertThrows(NotAuthorizedException.class, () -> favorites.getFavorites(admin));
    }

    @Test
    public void isFavorite_afterToggle_returnsTrue() {
        addRecipe(1, "Pancakes", RecipeStatus.PUBLISHED);
        favorites.toggleFavorite(ali, 1);
        assertTrue(favorites.isFavorite(ali, 1));
    }

    @Test
    public void isFavorite_administrator_returnsFalse() {
        assertFalse(favorites.isFavorite(admin, 1));
    }

    @Test
    public void isFavorite_nullUser_returnsFalse() {
        assertFalse(favorites.isFavorite(null, 1));
    }
}