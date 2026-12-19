package com.abdullah.foodrecipeapp.model;

/** Life-cycle states of a recipe (see the state transition diagram). */
public enum RecipeStatus {
    DRAFT,
    PENDING_REVIEW,
    PUBLISHED,
    REJECTED,
    ARCHIVED
}