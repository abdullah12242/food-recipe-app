package com.abdullah.foodrecipeapp.model;

import com.abdullah.foodrecipeapp.exception.InvalidRecipeException;

/** A recipe that is still being written. */
final class DraftState extends RecipeState {

    @Override
    RecipeStatus getStatus() {
        return RecipeStatus.DRAFT;
    }

    @Override
    void submit(Recipe recipe) {
        // precondition from the state diagram: all required data is present
        if (recipe.getIngredients().isEmpty() || recipe.getSteps().isEmpty()) {
            throw new InvalidRecipeException(
                    "A recipe needs ingredients and steps before it can be submitted");
        }
        recipe.setState(new PendingReviewState());
    }
}