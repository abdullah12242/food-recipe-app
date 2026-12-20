package com.abdullah.foodrecipeapp.exception;

/** Thrown when a recipe is moved to a status that is not allowed from its current status. */
public class InvalidStateTransitionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the illegal transition
     */
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}