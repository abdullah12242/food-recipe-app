package com.abdullah.foodrecipeapp.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.Review;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class RecipeJsonMapperTest {

    private Recipe sampleRecipe() {
        Recipe recipe = new RecipeBuilder(5, 10)
                .title("Pancakes")
                .servings(2)
                .addIngredient("Flour", 100, "g")
                .addIngredient("Milk", 200, "ml")
                .addStep("Mix", 0)
                .addStep("Fry", 120)
                .build();
        recipe.addReview(new Review(1, 4, "good"));
        recipe.restoreStatus(RecipeStatus.PUBLISHED);
        return recipe;
    }

    private Recipe roundTrip(Recipe recipe) {
        String json = RecipeJsonMapper.toJson(Collections.singletonList(recipe));
        List<Recipe> loaded = RecipeJsonMapper.fromJson(json);
        assertEquals(1, loaded.size());
        return loaded.get(0);
    }

    @Test
    public void roundTrip_keepsBasicFields() {
        Recipe loaded = roundTrip(sampleRecipe());
        assertEquals(5, loaded.getRecipeId());
        assertEquals(10, loaded.getAuthorId());
        assertEquals("Pancakes", loaded.getTitle());
        assertEquals(2, loaded.getServings());
        assertEquals(RecipeStatus.PUBLISHED, loaded.getStatus());
    }

    @Test
    public void roundTrip_keepsIngredientsAndSteps() {
        Recipe loaded = roundTrip(sampleRecipe());
        assertEquals(2, loaded.getIngredients().size());
        assertEquals("Milk", loaded.getIngredients().get(1).getName());
        assertEquals(200.0, loaded.getIngredients().get(1).getQuantity(), 0.001);
        assertEquals("ml", loaded.getIngredients().get(1).getUnit());
        assertEquals(2, loaded.getSteps().size());
        assertEquals("Fry", loaded.getSteps().get(1).getInstruction());
        assertEquals(120, loaded.getSteps().get(1).getTimerSeconds());
    }

    @Test
    public void roundTrip_keepsReviews() {
        Recipe loaded = roundTrip(sampleRecipe());
        assertEquals(1, loaded.getReviews().size());
        assertEquals(1, loaded.getReviews().get(0).getUserId());
        assertEquals(4, loaded.getReviews().get(0).getStars());
        assertEquals("good", loaded.getReviews().get(0).getComment());
    }
    @Test
    public void roundTrip_keepsCategory() {
        Recipe recipe = sampleRecipe();
        recipe.setCategoryId(3);
        assertEquals(3, roundTrip(recipe).getCategoryId());
    }
    @Test
    public void roundTrip_keepsRejectionReason() {
        Recipe recipe = new RecipeBuilder(6, 10).title("Soup").servings(2)
                .addIngredient("Water", 1, "l").addStep("Boil", 60).build();
        recipe.submit();
        recipe.reject("Add a photo");
        Recipe loaded = roundTrip(recipe);
        assertEquals(RecipeStatus.REJECTED, loaded.getStatus());
        assertEquals("Add a photo", loaded.getRejectionReason());
    }

    @Test
    public void fromJson_noRejectionReasonField_usesEmptyText() {
        String json = "[{\"id\":1,\"authorId\":2,\"title\":\"T\",\"servings\":2,"
                + "\"status\":\"DRAFT\",\"ingredients\":[],\"steps\":[],\"reviews\":[]}]";
        assertEquals("", RecipeJsonMapper.fromJson(json).get(0).getRejectionReason());
    }

    @Test
    public void fromJson_noCategoryField_usesZero() {
        String json = "[{\"id\":1,\"authorId\":2,\"title\":\"T\",\"servings\":2,"
                + "\"status\":\"DRAFT\",\"ingredients\":[],\"steps\":[],\"reviews\":[]}]";
        assertEquals(0, RecipeJsonMapper.fromJson(json).get(0).getCategoryId());
    }

    @Test
    public void roundTrip_emptyList_givesEmptyList() {
        String json = RecipeJsonMapper.toJson(Collections.<Recipe>emptyList());
        assertTrue(RecipeJsonMapper.fromJson(json).isEmpty());
    }

    @Test
    public void fromJson_notJson_throwsStorageException() {
        assertThrows(StorageException.class,
                () -> RecipeJsonMapper.fromJson("this is not json"));
    }

    @Test
    public void fromJson_notAList_throwsStorageException() {
        assertThrows(StorageException.class, () -> RecipeJsonMapper.fromJson("{}"));
    }

    @Test
    public void fromJson_missingTitle_throwsStorageException() {
        String json = "[{\"id\":1,\"authorId\":2,\"servings\":2,\"status\":\"DRAFT\","
                + "\"ingredients\":[],\"steps\":[],\"reviews\":[]}]";
        assertThrows(StorageException.class, () -> RecipeJsonMapper.fromJson(json));
    }

    @Test
    public void fromJson_unknownStatus_throwsStorageException() {
        String json = "[{\"id\":1,\"authorId\":2,\"title\":\"T\",\"servings\":2,"
                + "\"status\":\"FLYING\",\"ingredients\":[],\"steps\":[],\"reviews\":[]}]";
        assertThrows(StorageException.class, () -> RecipeJsonMapper.fromJson(json));
    }
}
