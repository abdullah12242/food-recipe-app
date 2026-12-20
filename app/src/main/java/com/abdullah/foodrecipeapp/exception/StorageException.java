package com.abdullah.foodrecipeapp.exception;

/** Thrown when saved data cannot be read or written. */
public class StorageException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message description of the problem
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * Creates the exception with the original cause.
     *
     * @param message description of the problem
     * @param cause   the exception that caused this one
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}