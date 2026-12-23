package com.abdullah.foodrecipeapp.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;
import com.abdullah.foodrecipeapp.exception.InvalidStateTransitionException;
import com.abdullah.foodrecipeapp.exception.NotAuthorizedException;
import com.abdullah.foodrecipeapp.model.Ingredient;
import com.abdullah.foodrecipeapp.model.Administrator;
import com.abdullah.foodrecipeapp.model.RegisteredUser;

public class RecipeControllerTest {

    private RecipeRepository repo;
    private RecipeController controller;

    private Recipe addRecipe(int id, int authorId, String title, String ingredient,
                             RecipeStatus status, int categoryId) {
        Recipe recipe = new RecipeBuilder(id, authorId).title(title).servings(2)
                .addIngredient(ingredient, 100, "g").addStep("Cook", 0).build();
        recipe.restoreStatus(status);
        recipe.setCategoryId(categoryId);
        repo.add(recipe);
        return recipe;
    }

    private Recipe published(int id, String title, String ingredient, int categoryId) {
        return addRecipe(id, 10, title, ingredient, RecipeStatus.PUBLISHED, categoryId);
    }

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        for (Recipe r : repo.getAll()) {
            repo.remove(r.getRecipeId());
        }
        controller = new RecipeController(repo);
    }
    private final RegisteredUser author = new RegisteredUser(10, "Author", "a@mail.com", "h");
    private final RegisteredUser stranger = new RegisteredUser(11, "Other", "o@mail.com", "h");
    private final Administrator admin = new Administrator(1, "Admin", "admin@mail.com", "h");

    @Test
    public void getRecipeFor_publishedRecipe_isVisibleToEveryone() {
        published(1, "Pancakes", "Flour", 0);
        assertEquals("Pancakes", controller.getRecipeFor(stranger, 1).getTitle());
        assertEquals("Pancakes", controller.getRecipeFor(null, 1).getTitle());
    }

    @Test
    public void getRecipeFor_pendingRecipe_isVisibleToItsAuthor() {
        addRecipe(1, 10, "Pending pie", "Flour", RecipeStatus.PENDING_REVIEW, 0);
        assertEquals("Pending pie", controller.getRecipeFor(author, 1).getTitle());
    }

    @Test
    public void getRecipeFor_pendingRecipe_isVisibleToAdministrator() {
        addRecipe(1, 10, "Pending pie", "Flour", RecipeStatus.PENDING_REVIEW, 0);
        assertEquals("Pending pie", controller.getRecipeFor(admin, 1).getTitle());
    }

    @Test
    public void getRecipeFor_pendingRecipe_isHiddenFromOtherUsers() {
        addRecipe(1, 10, "Pending pie", "Flour", RecipeStatus.PENDING_REVIEW, 0);
        assertThrows(RecipeNotFoundException.class, () -> controller.getRecipeFor(stranger, 1));
    }

    @Test
    public void getRecipeFor_pendingRecipe_isHiddenFromGuests() {
        addRecipe(1, 10, "Pending pie", "Flour", RecipeStatus.PENDING_REVIEW, 0);
        assertThrows(RecipeNotFoundException.class, () -> controller.getRecipeFor(null, 1));
    }

    @Test
    public void getRecipeFor_rejectedRecipe_isVisibleToItsAuthor() {
        addRecipe(1, 10, "Rejected roll", "Flour", RecipeStatus.REJECTED, 0);
        assertEquals(RecipeStatus.REJECTED, controller.getRecipeFor(author, 1).getStatus());
    }

    @Test
    public void getRecipeFor_unknownId_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class, () -> controller.getRecipeFor(admin, 99));
    }

    @Test
    public void constructor_nullRepository_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new RecipeController(null));
    }

    @Test
    public void searchRecipes_emptyQuery_returnsAllPublished() {
        published(1, "Pancakes", "Flour", 0);
        published(2, "Omelette", "Egg", 0);
        assertEquals(2, controller.searchRecipes("", RecipeController.ALL_CATEGORIES).size());
    }

    @Test
    public void searchRecipes_nullQuery_returnsAllPublished() {
        published(1, "Pancakes", "Flour", 0);
        assertEquals(1, controller.searchRecipes(null, RecipeController.ALL_CATEGORIES).size());
    }

    @Test
    public void searchRecipes_titlePart_findsRecipeIgnoringCase() {
        published(1, "Pancakes", "Flour", 0);
        published(2, "Omelette", "Egg", 0);
        List<Recipe> found = controller.searchRecipes("PAN", RecipeController.ALL_CATEGORIES);
        assertEquals(1, found.size());
        assertEquals("Pancakes", found.get(0).getTitle());
    }

    @Test
    public void searchRecipes_ingredientName_findsRecipe() {
        published(1, "Pancakes", "Flour", 0);
        published(2, "Omelette", "Egg", 0);
        List<Recipe> found = controller.searchRecipes("egg", RecipeController.ALL_CATEGORIES);
        assertEquals(1, found.size());
        assertEquals("Omelette", found.get(0).getTitle());
    }
    private Recipe newDraft(int id, int authorId) {
        return new RecipeBuilder(id, authorId).title("New " + id).servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
    }

    @Test
    public void nextRecipeId_calledTwice_returnsDifferentIds() {
        assertNotEquals(controller.nextRecipeId(), controller.nextRecipeId());
    }

    @Test
    public void submitRecipe_ownCompleteDraft_becomesPendingAndIsStored() {
        Recipe result = controller.submitRecipe(10, newDraft(1, 10));
        assertEquals(RecipeStatus.PENDING_REVIEW, result.getStatus());
        assertTrue(repo.findById(1).isPresent());
    }

    @Test
    public void submitRecipe_ownRecipe_isNotInSearchUntilApproved() {
        controller.submitRecipe(10, newDraft(1, 10));
        assertTrue(controller.searchRecipes("", RecipeController.ALL_CATEGORIES).isEmpty());
    }

    @Test
    public void submitRecipe_ownRecipe_appearsInMyRecipes() {
        controller.submitRecipe(10, newDraft(1, 10));
        assertEquals(1, controller.getMyRecipes(10).size());
    }

    @Test
    public void submitRecipe_someoneElsesRecipe_throwsNotAuthorizedAndStoresNothing() {
        assertThrows(NotAuthorizedException.class,
                () -> controller.submitRecipe(11, newDraft(1, 10)));
        assertFalse(repo.findById(1).isPresent());
    }

    @Test
    public void submitRecipe_nullRecipe_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> controller.submitRecipe(10, null));
    }

    @Test
    public void submitRecipe_recipeWithoutSteps_throwsInvalidRecipeExceptionAndStoresNothing() {
        Recipe incomplete = new Recipe(1, 10, "Empty", 2);
        incomplete.addIngredient(new Ingredient("Flour", 100, "g"));
        assertThrows(InvalidRecipeException.class, () -> controller.submitRecipe(10, incomplete));
        assertFalse(repo.findById(1).isPresent());
    }

    @Test
    public void submitRecipe_idAlreadyUsed_throwsException() {
        addRecipe(1, 10, "Old", "Flour", RecipeStatus.PUBLISHED, 0);
        assertThrows(IllegalArgumentException.class,
                () -> controller.submitRecipe(10, newDraft(1, 10)));
    }

    @Test
    public void submitRecipe_alreadyPendingRecipe_throwsInvalidStateTransitionException() {
        Recipe pending = newDraft(1, 10);
        pending.submit();
        assertThrows(InvalidStateTransitionException.class,
                () -> controller.submitRecipe(10, pending));
    }

    @Test
    public void searchRecipes_noMatch_returnsEmptyList() {
        published(1, "Pancakes", "Flour", 0);
        assertTrue(controller.searchRecipes("pizza", RecipeController.ALL_CATEGORIES).isEmpty());
    }

    @Test
    public void searchRecipes_draftAndPendingRecipes_areNotReturned() {
        published(1, "Pancakes", "Flour", 0);
        addRecipe(2, 10, "Draft cake", "Flour", RecipeStatus.DRAFT, 0);
        addRecipe(3, 10, "Pending pie", "Flour", RecipeStatus.PENDING_REVIEW, 0);
        assertEquals(1, controller.searchRecipes("", RecipeController.ALL_CATEGORIES).size());
    }

    @Test
    public void searchRecipes_categoryFilter_returnsOnlyThatCategory() {
        published(1, "Pancakes", "Flour", 1);
        published(2, "Omelette", "Egg", 2);
        List<Recipe> found = controller.searchRecipes("", 2);
        assertEquals(1, found.size());
        assertEquals("Omelette", found.get(0).getTitle());
    }

    @Test
    public void searchRecipes_queryAndCategory_bothMustMatch() {
        published(1, "Pancakes", "Flour", 1);
        published(2, "Pasta", "Flour", 1);
        published(3, "Pizza", "Flour", 2);
        assertEquals(2, controller.searchRecipes("flour", 1).size());
    }

    @Test
    public void searchRecipes_negativeCategory_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> controller.searchRecipes("", -1));
    }

    @Test
    public void searchRecipes_results_areSortedByTitleIgnoringCase() {
        published(1, "Zucchini soup", "Zucchini", 0);
        published(2, "apple pie", "Apple", 0);
        published(3, "Burger", "Beef", 0);
        List<Recipe> found = controller.searchRecipes("", RecipeController.ALL_CATEGORIES);
        assertEquals("apple pie", found.get(0).getTitle());
        assertEquals("Burger", found.get(1).getTitle());
        assertEquals("Zucchini soup", found.get(2).getTitle());
    }

    @Test
    public void getRecipe_publishedRecipe_returnsIt() {
        published(1, "Pancakes", "Flour", 0);
        assertEquals("Pancakes", controller.getRecipe(1).getTitle());
    }

    @Test
    public void getRecipe_unknownId_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class, () -> controller.getRecipe(99));
    }

    @Test
    public void getRecipe_draftRecipe_throwsRecipeNotFoundException() {
        addRecipe(1, 10, "Draft cake", "Flour", RecipeStatus.DRAFT, 0);
        assertThrows(RecipeNotFoundException.class, () -> controller.getRecipe(1));
    }

    @Test
    public void getMyRecipes_returnsAllStatusesOfThatAuthorOnly() {
        addRecipe(1, 10, "Pancakes", "Flour", RecipeStatus.PUBLISHED, 0);
        addRecipe(2, 10, "Draft cake", "Flour", RecipeStatus.DRAFT, 0);
        addRecipe(3, 11, "Other author", "Flour", RecipeStatus.PUBLISHED, 0);
        List<Recipe> mine = controller.getMyRecipes(10);
        assertEquals(2, mine.size());
        assertEquals(1, mine.get(0).getRecipeId());
        assertEquals(2, mine.get(1).getRecipeId());
    }
}