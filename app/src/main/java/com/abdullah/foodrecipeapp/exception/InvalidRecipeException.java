package com.abdullah.foodrecipeapp.exception;

/** Thrown when a recipe has missing or invalid data. */
public class InvalidRecipeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of what is wrong
     */
    public InvalidRecipeException(String message) {
        super(message);
    }
}