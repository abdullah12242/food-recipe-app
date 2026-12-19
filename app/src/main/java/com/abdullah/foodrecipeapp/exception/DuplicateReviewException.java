package com.abdullah.foodrecipeapp.exception;

/** Thrown when a user tries to review the same recipe twice. */
public class DuplicateReviewException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the problem
     */
    public DuplicateReviewException(String message) {
        super(message);
    }
}