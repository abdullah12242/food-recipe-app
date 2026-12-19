package com.abdullah.foodrecipeapp.model;

/** Base class of every account in the app. */
public abstract class User {

    private final int userId;
    private String name;
    private final String email;
    private final String passwordHash;

    /**
     * Creates a user.
     *
     * @param userId       unique id
     * @param name         display name
     * @param email        login e-mail
     * @param passwordHash hashed password (never the plain password)
     */
    protected User(int userId, String name, String email, String passwordHash) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    /** @return the user id */
    public int getUserId() {
        return userId;
    }

    /** @return the display name */
    public String getName() {
        return name;
    }

    /** @param name the new display name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the e-mail address */
    public String getEmail() {
        return email;
    }

    /** @return the stored password hash */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Compares a typed-password hash with the stored one.
     *
     * @param hash hash of the typed password
     * @return true if they match
     */
    public boolean checkPasswordHash(String hash) {
        return passwordHash != null && passwordHash.equals(hash);
    }

    /** @return the role name, for example "REGISTERED_USER" */
    public abstract String getRole();
}