package com.abdullah.foodrecipeapp.util;

/** Creates and checks salted password hashes. */
public final class PasswordHasher {

    private PasswordHasher() {
    }

    /**
     * Hashes a password with a new random salt.
     *
     * @param password the plain password, not empty
     * @return text in the form salt:hash (both Base64)
     */
    public static String hash(String password) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Checks a typed password against a stored salt:hash value.
     *
     * @param password the typed password
     * @param stored   the value created by hash
     * @return true if the password matches
     */
    public static boolean verify(String password, String stored) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
