package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import com.abdullah.foodrecipeapp.exception.DuplicateReviewException;

public class RecipeTest {

    private Recipe recipe;

    @Before
    public void setUp() {
        recipe = new Recipe(1, 10, "Pancakes", 2);
        recipe.addIngredient(new Ingredient("Flour", 100, "g"));
        recipe.addIngredient(new Ingredient("Milk", 200, "ml"));
    }

    @Test
    public void scaleServings_doubleServings_doublesQuantities() {
        List<Ingredient> scaled = recipe.scaleServings(4);
        assertEquals(200.0, scaled.get(0).getQuantity(), 0.001);
        assertEquals(400.0, scaled.get(1).getQuantity(), 0.001);
    }
    @Test
    public void addReview_differentUsers_addsBoth() {
        recipe.addReview(new Review(1, 4, "good"));
        recipe.addReview(new Review(2, 5, "great"));
        assertEquals(2, recipe.getReviews().size());
    }

    @Test
    public void addReview_sameUserTwice_throwsDuplicateReviewException() {
        recipe.addReview(new Review(1, 4, "good"));
        assertThrows(DuplicateReviewException.class,
                () -> recipe.addReview(new Review(1, 5, "again")));
    }

    @Test
    public void getAvgRating_twoReviews_returnsAverage() {
        recipe.addReview(new Review(1, 4, "good"));
        recipe.addReview(new Review(2, 5, "great"));
        assertEquals(4.5, recipe.getAvgRating(), 0.001);
    }
    @Test
    public void getCategoryId_newRecipe_isZero() {
        assertEquals(0, recipe.getCategoryId());
    }

    @Test
    public void setCategoryId_validId_isStored() {
        recipe.setCategoryId(3);
        assertEquals(3, recipe.getCategoryId());
    }

    @Test
    public void setCategoryId_negativeId_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> recipe.setCategoryId(-1));
    }

    @Test
    public void getAvgRating_noReviews_returnsZero() {
        assertEquals(0.0, recipe.getAvgRating(), 0.001);
    }

    @Test
    public void scaleServings_sameServings_keepsQuantities() {
        List<Ingredient> scaled = recipe.scaleServings(2);
        assertEquals(100.0, scaled.get(0).getQuantity(), 0.001);
    }

    @Test
    public void scaleServings_zeroServings_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> recipe.scaleServings(0));
    }

    @Test
    public void scaleServings_negativeServings_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> recipe.scaleServings(-1));
    }

    @Test
    public void constructor_blankTitle_throwsInvalidRecipeException() {
        assertThrows(InvalidRecipeException.class, () -> new Recipe(2, 10, " ", 2));
    }
}