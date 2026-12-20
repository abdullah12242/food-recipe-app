package com.abdullah.foodrecipeapp.model;

import com.abdullah.foodrecipeapp.exception.InvalidStateTransitionException;

/**
 * State pattern: base class of all recipe states. By default every action is
 * illegal; each state overrides only the actions it allows.
 */
abstract class RecipeState {

    /** @return the status this state stands for */
    abstract RecipeStatus getStatus();

    /** @param recipe the recipe that is submitted */
    void submit(Recipe recipe) {
        throw illegal("submit");
    }

    /** @param recipe the recipe that is approved */
    void approve(Recipe recipe) {
        throw illegal("approve");
    }

    /** @param recipe the recipe that is rejected */
    void reject(Recipe recipe) {
        throw illegal("reject");
    }

    /** @param recipe the recipe that is reopened for editing */
    void reopen(Recipe recipe) {
        throw illegal("reopen");
    }

    /** @param recipe the recipe that is archived */
    void archive(Recipe recipe) {
        throw illegal("archive");
    }

    /** @param recipe the recipe that is restored */
    void restore(Recipe recipe) {
        throw illegal("restore");
    }

    /**
     * Creates the state object for a status, for example when loading from a file.
     *
     * @param status the status, not null
     * @return the matching state
     */
    static RecipeState of(RecipeStatus status) {
        switch (status) {
            case DRAFT:
                return new DraftState();
            case PENDING_REVIEW:
                return new PendingReviewState();
            case PUBLISHED:
                return new PublishedState();
            case REJECTED:
                return new RejectedState();
            case ARCHIVED:
                return new ArchivedState();
            default:
                throw new IllegalArgumentException("Unknown status: " + status);
        }
    }

    private InvalidStateTransitionException illegal(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " a recipe that is " + getStatus());
    }
}