package com.abdullah.foodrecipeapp.exception;

/** Thrown when a recipe does not exist or is not published yet. */
public class RecipeNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the problem
     */
    public RecipeNotFoundException(String message) {
        super(message);
    }
}
