package com.abdullah.foodrecipeapp.model;

/** A recipe that waits for the administrator's decision. */
final class PendingReviewState extends RecipeState {

    @Override
    RecipeStatus getStatus() {
        return RecipeStatus.PENDING_REVIEW;
    }

    @Override
    void approve(Recipe recipe) {
        recipe.setState(new PublishedState());
    }

    @Override
    void reject(Recipe recipe) {
        recipe.setState(new RejectedState());
    }
}