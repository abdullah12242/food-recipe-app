package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;
import com.abdullah.foodrecipeapp.exception.InvalidStateTransitionException;
import org.junit.Before;
import org.junit.Test;

public class RecipeStateTest {

    private Recipe recipe;

    @Before
    public void setUp() {
        recipe = new RecipeBuilder(1, 10).title("Pancakes").servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    @Test
    public void newRecipe_isDraft() {
        assertEquals(RecipeStatus.DRAFT, recipe.getStatus());
    }

    @Test
    public void getRejectionReason_newRecipe_isEmpty() {
        assertEquals("", recipe.getRejectionReason());
    }

    @Test
    public void submit_completeDraft_becomesPendingReview() {
        recipe.submit();
        assertEquals(RecipeStatus.PENDING_REVIEW, recipe.getStatus());
    }

    @Test
    public void submit_withoutSteps_throwsInvalidRecipeException() {
        Recipe incomplete = new Recipe(2, 10, "Empty", 2);
        incomplete.addIngredient(new Ingredient("Flour", 100, "g"));
        assertThrows(InvalidRecipeException.class, incomplete::submit);
        assertEquals(RecipeStatus.DRAFT, incomplete.getStatus());
    }

    @Test
    public void submit_withoutIngredients_throwsInvalidRecipeException() {
        Recipe incomplete = new Recipe(2, 10, "Empty", 2);
        incomplete.addStep(new RecipeStep(1, "Mix", 0));
        assertThrows(InvalidRecipeException.class, incomplete::submit);
    }

    @Test
    public void submit_twice_throwsInvalidStateTransitionException() {
        recipe.submit();
        assertThrows(InvalidStateTransitionException.class, recipe::submit);
    }

    @Test
    public void approve_pendingRecipe_becomesPublished() {
        recipe.submit();
        recipe.approve();
        assertEquals(RecipeStatus.PUBLISHED, recipe.getStatus());
    }

    @Test
    public void approve_draftRecipe_throwsInvalidStateTransitionException() {
        assertThrows(InvalidStateTransitionException.class, recipe::approve);
        assertEquals(RecipeStatus.DRAFT, recipe.getStatus());
    }

    @Test
    public void approve_publishedRecipe_throwsInvalidStateTransitionException() {
        recipe.submit();
        recipe.approve();
        assertThrows(InvalidStateTransitionException.class, recipe::approve);
    }

    @Test
    public void reject_pendingWithReason_becomesRejectedAndStoresReason() {
        recipe.submit();
        recipe.reject("Photo is missing");
        assertEquals(RecipeStatus.REJECTED, recipe.getStatus());
        assertEquals("Photo is missing", recipe.getRejectionReason());
    }

    @Test
    public void reject_blankReason_throwsExceptionAndStaysPending() {
        recipe.submit();
        assertThrows(IllegalArgumentException.class, () -> recipe.reject("  "));
        assertEquals(RecipeStatus.PENDING_REVIEW, recipe.getStatus());
    }

    @Test
    public void reject_nullReason_throwsException() {
        recipe.submit();
        assertThrows(IllegalArgumentException.class, () -> recipe.reject(null));
    }

    @Test
    public void reject_draftRecipe_throwsInvalidStateTransitionException() {
        assertThrows(InvalidStateTransitionException.class, () -> recipe.reject("No reason"));
    }

    @Test
    public void reopen_rejectedRecipe_becomesDraftAndKeepsReason() {
        recipe.submit();
        recipe.reject("Add more detail");
        recipe.reopen();
        assertEquals(RecipeStatus.DRAFT, recipe.getStatus());
        assertEquals("Add more detail", recipe.getRejectionReason());
    }

    @Test
    public void reopen_draftRecipe_throwsInvalidStateTransitionException() {
        assertThrows(InvalidStateTransitionException.class, recipe::reopen);
    }

    @Test
    public void submit_afterReopen_becomesPendingAgain() {
        recipe.submit();
        recipe.reject("Add more detail");
        recipe.reopen();
        recipe.submit();
        assertEquals(RecipeStatus.PENDING_REVIEW, recipe.getStatus());
    }

    @Test
    public void archive_publishedRecipe_becomesArchived() {
        recipe.submit();
        recipe.approve();
        recipe.archive();
        assertEquals(RecipeStatus.ARCHIVED, recipe.getStatus());
    }

    @Test
    public void archive_draftRecipe_throwsInvalidStateTransitionException() {
        assertThrows(InvalidStateTransitionException.class, recipe::archive);
    }

    @Test
    public void restore_archivedRecipe_becomesPublished() {
        recipe.submit();
        recipe.approve();
        recipe.archive();
        recipe.restore();
        assertEquals(RecipeStatus.PUBLISHED, recipe.getStatus());
    }

    @Test
    public void restore_publishedRecipe_throwsInvalidStateTransitionException() {
        recipe.submit();
        recipe.approve();
        assertThrows(InvalidStateTransitionException.class, recipe::restore);
    }

    @Test
    public void restoreStatus_published_thenArchiveWorks() {
        recipe.restoreStatus(RecipeStatus.PUBLISHED);
        recipe.archive();
        assertEquals(RecipeStatus.ARCHIVED, recipe.getStatus());
    }

    @Test
    public void restoreStatus_pending_thenApproveWorks() {
        recipe.restoreStatus(RecipeStatus.PENDING_REVIEW);
        recipe.approve();
        assertEquals(RecipeStatus.PUBLISHED, recipe.getStatus());
    }
}
