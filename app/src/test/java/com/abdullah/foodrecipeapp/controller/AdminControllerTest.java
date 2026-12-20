package com.abdullah.foodrecipeapp.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.InvalidStateTransitionException;
import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Administrator;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import com.abdullah.foodrecipeapp.repository.UserRepository;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class AdminControllerTest {

    private RecipeRepository repo;
    private AdminController admin;
    private User adminUser;
    private User normalUser;
    private RecipeListener listener;
    private int notifications;

    private Recipe recipe(int id) {
        return new RecipeBuilder(id, 10).title("Recipe " + id).servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    private Recipe pending(int id) {
        Recipe recipe = recipe(id);
        recipe.submit();
        repo.add(recipe);
        return recipe;
    }

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        for (Recipe r : repo.getAll()) {
            repo.remove(r.getRecipeId());
        }
        adminUser = new Administrator(1, "Sara", "sara@mail.com", "h");
        normalUser = new RegisteredUser(2, "Ali", "ali@mail.com", "h");
        admin = new AdminController(repo, new AuthController(new UserRepository()));

        notifications = 0;
        listener = () -> notifications++;
        repo.addListener(listener);
    }

    @After
    public void tearDown() {
        repo.removeListener(listener);
    }

    @Test
    public void constructor_nullRepository_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new AdminController(null, new AuthController(new UserRepository())));
    }

    @Test
    public void constructor_nullAuth_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new AdminController(repo, null));
    }

    @Test
    public void getPendingRecipes_admin_returnsOnlyPendingSortedById() {
        pending(3);
        pending(1);
        repo.add(recipe(2));
        List<Recipe> list = admin.getPendingRecipes(adminUser);
        assertEquals(2, list.size());
        assertEquals(1, list.get(0).getRecipeId());
        assertEquals(3, list.get(1).getRecipeId());
    }

    @Test
    public void getPendingRecipes_normalUser_throwsNotAuthorizedException() {
        assertThrows(NotAuthorizedException.class, () -> admin.getPendingRecipes(normalUser));
    }

    @Test
    public void getPendingRecipes_nullUser_throwsNotAuthorizedException() {
        assertThrows(NotAuthorizedException.class, () -> admin.getPendingRecipes(null));
    }

    @Test
    public void approveRecipe_pendingRecipe_becomesPublished() {
        Recipe recipe = pending(1);
        Recipe result = admin.approveRecipe(adminUser, 1);
        assertEquals(RecipeStatus.PUBLISHED, result.getStatus());
        assertEquals(RecipeStatus.PUBLISHED, recipe.getStatus());
    }

    @Test
    public void approveRecipe_success_notifiesListeners() {
        pending(1);
        notifications = 0;
        admin.approveRecipe(adminUser, 1);
        assertEquals(1, notifications);
    }

    @Test
    public void approveRecipe_normalUser_throwsAndRecipeStaysPending() {
        Recipe recipe = pending(1);
        assertThrows(NotAuthorizedException.class, () -> admin.approveRecipe(normalUser, 1));
        assertEquals(RecipeStatus.PENDING_REVIEW, recipe.getStatus());
    }

    @Test
    public void approveRecipe_unknownId_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class, () -> admin.approveRecipe(adminUser, 99));
    }

    @Test
    public void approveRecipe_draftRecipe_throwsInvalidStateTransitionException() {
        repo.add(recipe(1));
        assertThrows(InvalidStateTransitionException.class,
                () -> admin.approveRecipe(adminUser, 1));
    }

    @Test
    public void approveRecipe_alreadyPublished_throwsInvalidStateTransitionException() {
        pending(1);
        admin.approveRecipe(adminUser, 1);
        assertThrows(InvalidStateTransitionException.class,
                () -> admin.approveRecipe(adminUser, 1));
    }

    @Test
    public void approveRecipe_failure_doesNotNotifyListeners() {
        repo.add(recipe(1));
        notifications = 0;
        assertThrows(InvalidStateTransitionException.class,
                () -> admin.approveRecipe(adminUser, 1));
        assertEquals(0, notifications);
    }

    @Test
    public void rejectRecipe_withReason_becomesRejectedAndKeepsReason() {
        pending(1);
        Recipe result = admin.rejectRecipe(adminUser, 1, "Photo is missing");
        assertEquals(RecipeStatus.REJECTED, result.getStatus());
        assertEquals("Photo is missing", result.getRejectionReason());
    }

    @Test
    public void rejectRecipe_blankReason_throwsAndStaysPending() {
        Recipe recipe = pending(1);
        assertThrows(IllegalArgumentException.class, () -> admin.rejectRecipe(adminUser, 1, " "));
        assertEquals(RecipeStatus.PENDING_REVIEW, recipe.getStatus());
    }

    @Test
    public void rejectRecipe_normalUser_throwsNotAuthorizedException() {
        pending(1);
        assertThrows(NotAuthorizedException.class,
                () -> admin.rejectRecipe(normalUser, 1, "No reason"));
    }

    @Test
    public void rejectRecipe_unknownId_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class,
                () -> admin.rejectRecipe(adminUser, 99, "No reason"));
    }

    @Test
    public void rejectRecipe_success_notifiesListeners() {
        pending(1);
        notifications = 0;
        admin.rejectRecipe(adminUser, 1, "Too short");
        assertEquals(1, notifications);
    }

    @Test
    public void rejectedRecipe_isNoLongerPending() {
        pending(1);
        admin.rejectRecipe(adminUser, 1, "Too short");
        assertTrue(admin.getPendingRecipes(adminUser).isEmpty());
    }

    @Test
    public void approvedRecipe_appearsInSearch() {
        pending(1);
        RecipeController recipes = new RecipeController(repo);
        assertTrue(recipes.searchRecipes("", RecipeController.ALL_CATEGORIES).isEmpty());
        admin.approveRecipe(adminUser, 1);
        assertEquals(1, recipes.searchRecipes("", RecipeController.ALL_CATEGORIES).size());
    }
}