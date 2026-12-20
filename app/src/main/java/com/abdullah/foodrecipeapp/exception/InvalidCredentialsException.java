package com.abdullah.foodrecipeapp.exception;

/** Thrown when a login fails because of a wrong e-mail or password. */
public class InvalidCredentialsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the problem
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }
}