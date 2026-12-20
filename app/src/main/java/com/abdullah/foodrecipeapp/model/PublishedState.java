package com.abdullah.foodrecipeapp.model;

/** A recipe that every user can see. */
final class PublishedState extends RecipeState {

    @Override
    RecipeStatus getStatus() {
        return RecipeStatus.PUBLISHED;
    }

    @Override
    void archive(Recipe recipe) {
        recipe.setState(new ArchivedState());
    }
}