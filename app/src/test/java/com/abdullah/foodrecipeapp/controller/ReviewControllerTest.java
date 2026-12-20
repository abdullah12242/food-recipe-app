package com.abdullah.foodrecipeapp.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.abdullah.foodrecipeapp.exception.DuplicateReviewException;
import com.abdullah.foodrecipeapp.exception.RecipeNotFoundException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.Review;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import com.abdullah.foodrecipeapp.repository.RecipeRepository;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ReviewControllerTest {

    private RecipeRepository repo;
    private ReviewController reviews;
    private Recipe recipe;
    private RecipeListener listener;
    private int notifications;

    @Before
    public void setUp() {
        repo = RecipeRepository.getInstance();
        for (Recipe r : repo.getAll()) {
            repo.remove(r.getRecipeId());
        }
        recipe = new RecipeBuilder(1, 10).title("Pancakes").servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
        recipe.restoreStatus(RecipeStatus.PUBLISHED);
        repo.add(recipe);
        reviews = new ReviewController(repo, new RecipeController(repo));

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
                () -> new ReviewController(null, new RecipeController(repo)));
    }

    @Test
    public void constructor_nullRecipeController_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new ReviewController(repo, null));
    }

    @Test
    public void addReview_validData_returnsReviewAndStoresIt() {
        Review review = reviews.addReview(2, 1, 5, "great");
        assertEquals(5, review.getStars());
        assertEquals(1, recipe.getReviews().size());
    }

    @Test
    public void addReview_twoUsers_updatesAverageRating() {
        reviews.addReview(2, 1, 4, "good");
        reviews.addReview(3, 1, 5, "great");
        assertEquals(4.5, recipe.getAvgRating(), 0.001);
    }

    @Test
    public void addReview_success_notifiesListeners() {
        reviews.addReview(2, 1, 5, "great");
        assertEquals(1, notifications);
    }

    @Test
    public void addReview_sameUserTwice_throwsDuplicateAndDoesNotNotify() {
        reviews.addReview(2, 1, 5, "great");
        assertThrows(DuplicateReviewException.class, () -> reviews.addReview(2, 1, 3, "again"));
        assertEquals(1, recipe.getReviews().size());
        assertEquals(1, notifications);
    }

    @Test
    public void addReview_zeroStars_throwsExceptionAndAddsNothing() {
        assertThrows(IllegalArgumentException.class, () -> reviews.addReview(2, 1, 0, "bad"));
        assertEquals(0, recipe.getReviews().size());
    }

    @Test
    public void addReview_sixStars_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> reviews.addReview(2, 1, 6, "wow"));
    }

    @Test
    public void addReview_unknownRecipe_throwsRecipeNotFoundException() {
        assertThrows(RecipeNotFoundException.class, () -> reviews.addReview(2, 99, 5, "x"));
    }

    @Test
    public void addReview_unpublishedRecipe_throwsRecipeNotFoundException() {
        Recipe draft = new RecipeBuilder(2, 10).title("Draft").servings(2)
                .addIngredient("Flour", 100, "g").addStep("Mix", 0).build();
        repo.add(draft);
        assertThrows(RecipeNotFoundException.class, () -> reviews.addReview(2, 2, 5, "x"));
    }

    @Test
    public void hasReviewed_afterReview_returnsTrueOnlyForThatUser() {
        reviews.addReview(2, 1, 5, "great");
        assertTrue(reviews.hasReviewed(2, 1));
        assertFalse(reviews.hasReviewed(3, 1));
    }

    @Test
    public void hasReviewed_noReviewYet_returnsFalse() {
        assertFalse(reviews.hasReviewed(2, 1));
    }
}