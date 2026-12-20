package com.abdullah.foodrecipeapp.exception;

/** Thrown when a user tries an action that needs a role or ownership the user does not have. */
public class NotAuthorizedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the problem
     */
    public NotAuthorizedException(String message) {
        super(message);
    }
}