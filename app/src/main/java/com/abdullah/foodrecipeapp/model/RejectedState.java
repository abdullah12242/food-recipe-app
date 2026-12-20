package com.abdullah.foodrecipeapp.model;

/** A recipe the administrator rejected; the author may edit it and try again. */
final class RejectedState extends RecipeState {

    @Override
    RecipeStatus getStatus() {
        return RecipeStatus.REJECTED;
    }

    @Override
    void reopen(Recipe recipe) {
        recipe.setState(new DraftState());
    }
}