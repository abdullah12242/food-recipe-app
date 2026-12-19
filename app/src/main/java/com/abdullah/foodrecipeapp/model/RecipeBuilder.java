package com.abdullah.foodrecipeapp.model;

import java.util.ArrayList;
import java.util.List;

/** Builder that creates a Recipe step by step and checks it in build(). */
public class RecipeBuilder {

    private final int recipeId;
    private final int authorId;
    private String title;
    private int servings;
    private final List<Ingredient> ingredients = new ArrayList<>();
    private final List<RecipeStep> steps = new ArrayList<>();

    /**
     * Starts a new builder.
     *
     * @param recipeId unique id of the recipe
     * @param authorId id of the author
     */
    public RecipeBuilder(int recipeId, int authorId) {
        this.recipeId = recipeId;
        this.authorId = authorId;
    }

    /**
     * Sets the title.
     *
     * @param title recipe title
     * @return this builder
     */
    public RecipeBuilder title(String title) {
        this.title = title;
        return this;
    }

    /**
     * Sets the number of servings.
     *
     * @param servings servings, greater than 0
     * @return this builder
     */
    public RecipeBuilder servings(int servings) {
        this.servings = servings;
        return this;
    }

    /**
     * Adds an ingredient.
     *
     * @param name     ingredient name
     * @param quantity amount, greater than 0
     * @param unit     unit such as "g"
     * @return this builder
     */
    public RecipeBuilder addIngredient(String name, double quantity, String unit) {
        ingredients.add(new Ingredient(name, quantity, unit));
        return this;
    }

    /**
     * Adds the next cooking step. Step numbers are assigned automatically.
     *
     * @param instruction  what to do
     * @param timerSeconds timer length, 0 for none
     * @return this builder
     */
    public RecipeBuilder addStep(String instruction, int timerSeconds) {
        steps.add(new RecipeStep(steps.size() + 1, instruction, timerSeconds));
        return this;
    }

    /**
     * Creates the recipe after checking that it is complete.
     *
     * @return a new draft recipe
     */
    public Recipe build() {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
