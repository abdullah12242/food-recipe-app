package com.abdullah.foodrecipeapp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;
import org.junit.Test;

public class RecipeBuilderTest {

    private RecipeBuilder validBuilder() {
        return new RecipeBuilder(1, 10)
                .title("Pancakes")
                .servings(2)
                .addIngredient("Flour", 100, "g")
                .addStep("Mix everything", 0);
    }

    @Test
    public void build_validData_createsDraftRecipe() {
        Recipe recipe = validBuilder().build();
        assertEquals("Pancakes", recipe.getTitle());
        assertEquals(RecipeStatus.DRAFT, recipe.getStatus());
        assertEquals(1, recipe.getIngredients().size());
        assertEquals(1, recipe.getSteps().size());
    }

    @Test
    public void build_twoSteps_numbersThemAutomatically() {
        Recipe recipe = validBuilder().addStep("Fry", 120).build();
        assertEquals(1, recipe.getSteps().get(0).getStepNo());
        assertEquals(2, recipe.getSteps().get(1).getStepNo());
    }

    @Test
    public void build_noIngredients_throwsException() {
        RecipeBuilder builder = new RecipeBuilder(1, 10)
                .title("Pancakes").servings(2).addStep("Mix", 0);
        assertThrows(InvalidRecipeException.class, builder::build);
    }

    @Test
    public void build_noSteps_throwsException() {
        RecipeBuilder builder = new RecipeBuilder(1, 10)
                .title("Pancakes").servings(2).addIngredient("Flour", 100, "g");
        assertThrows(InvalidRecipeException.class, builder::build);
    }

    @Test
    public void build_blankTitle_throwsException() {
        assertThrows(InvalidRecipeException.class, () -> validBuilder().title(" ").build());
    }

    @Test
    public void build_zeroServings_throwsException() {
        assertThrows(InvalidRecipeException.class, () -> validBuilder().servings(0).build());
    }
}