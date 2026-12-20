package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Ingredient;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.RecipeStep;
import com.abdullah.foodrecipeapp.model.Review;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import static com.abdullah.foodrecipeapp.repository.JsonFields.optional;
import static com.abdullah.foodrecipeapp.repository.JsonFields.require;
import static com.abdullah.foodrecipeapp.repository.JsonFields.optionalInt;

/** Converts recipes to JSON text and back. */
public final class RecipeJsonMapper {

    private RecipeJsonMapper() {
    }

    /**
     * Converts recipes to JSON text.
     *
     * @param recipes the recipes to save
     * @return JSON text
     */
    public static String toJson(List<Recipe> recipes) {
        JsonArray array = new JsonArray();
        for (Recipe recipe : recipes) {
            array.add(toJsonObject(recipe));
        }
        return new GsonBuilder().setPrettyPrinting().create().toJson(array);
    }

    /**
     * Reads recipes from JSON text.
     *
     * @param json JSON text produced by toJson
     * @return the recipes
     * @throws StorageException if the text is not valid recipe data
     */
    public static List<Recipe> fromJson(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonArray()) {
                throw new StorageException("Recipe data must be a JSON list");
            }
            List<Recipe> recipes = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray()) {
                recipes.add(toRecipe(element.getAsJsonObject()));
            }
            return recipes;
        } catch (StorageException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new StorageException("Recipe data is invalid: " + e.getMessage(), e);
        }
    }
    private static JsonObject toJsonObject(Recipe recipe) {
        // lock the recipe, so the saved data is one consistent snapshot
        synchronized (recipe) {
            return writeRecipe(recipe);
        }
    }
    private static JsonObject writeRecipe(Recipe recipe) {
        JsonObject o = new JsonObject();
        o.addProperty("id", recipe.getRecipeId());
        o.addProperty("authorId", recipe.getAuthorId());
        o.addProperty("title", recipe.getTitle());
        o.addProperty("servings", recipe.getServings());
        o.addProperty("status", recipe.getStatus().name());
        o.addProperty("categoryId", recipe.getCategoryId());
        o.addProperty("rejectionReason", recipe.getRejectionReason());

        JsonArray ingredients = new JsonArray();
        for (Ingredient i : recipe.getIngredients()) {
            JsonObject io = new JsonObject();
            io.addProperty("name", i.getName());
            io.addProperty("quantity", i.getQuantity());
            io.addProperty("unit", i.getUnit() == null ? "" : i.getUnit());
            ingredients.add(io);
        }
        o.add("ingredients", ingredients);

        JsonArray steps = new JsonArray();
        for (RecipeStep s : recipe.getSteps()) {
            JsonObject so = new JsonObject();
            so.addProperty("stepNo", s.getStepNo());
            so.addProperty("instruction", s.getInstruction());
            so.addProperty("timerSeconds", s.getTimerSeconds());
            steps.add(so);
        }
        o.add("steps", steps);

        JsonArray reviews = new JsonArray();
        for (Review r : recipe.getReviews()) {
            JsonObject ro = new JsonObject();
            ro.addProperty("userId", r.getUserId());
            ro.addProperty("stars", r.getStars());
            ro.addProperty("comment", r.getComment());
            reviews.add(ro);
        }
        o.add("reviews", reviews);
        return o;
    }

    private static Recipe toRecipe(JsonObject o) {
        Recipe recipe = new Recipe(
                require(o, "id").getAsInt(),
                require(o, "authorId").getAsInt(),
                require(o, "title").getAsString(),
                require(o, "servings").getAsInt());

        for (JsonElement e : require(o, "ingredients").getAsJsonArray()) {
            JsonObject i = e.getAsJsonObject();
            recipe.addIngredient(new Ingredient(
                    require(i, "name").getAsString(),
                    require(i, "quantity").getAsDouble(),
                    optional(i, "unit")));
        }
        for (JsonElement e : require(o, "steps").getAsJsonArray()) {
            JsonObject s = e.getAsJsonObject();
            recipe.addStep(new RecipeStep(
                    require(s, "stepNo").getAsInt(),
                    require(s, "instruction").getAsString(),
                    require(s, "timerSeconds").getAsInt()));
        }
        for (JsonElement e : require(o, "reviews").getAsJsonArray()) {
            JsonObject r = e.getAsJsonObject();
            recipe.addReview(new Review(
                    require(r, "userId").getAsInt(),
                    require(r, "stars").getAsInt(),
                    optional(r, "comment")));
        }
        recipe.setCategoryId(optionalInt(o, "categoryId", 0));
        recipe.restoreStatus(RecipeStatus.valueOf(require(o, "status").getAsString()));
        recipe.restoreRejectionReason(optional(o, "rejectionReason"));
        return recipe;
    }


}