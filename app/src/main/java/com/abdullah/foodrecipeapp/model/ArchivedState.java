package com.abdullah.foodrecipeapp.model;

/** A recipe that is hidden from search but not deleted. */
final class ArchivedState extends RecipeState {

    @Override
    RecipeStatus getStatus() {
        return RecipeStatus.ARCHIVED;
    }

    @Override
    void restore(Recipe recipe) {
        recipe.setState(new PublishedState());
    }
}