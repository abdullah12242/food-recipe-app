package com.abdullah.foodrecipeapp.model;

/** Factory that creates the correct User subclass for a role name. */
public final class UserFactory {

    /** Role name of a normal user. */
    public static final String ROLE_REGISTERED = "REGISTERED_USER";
    /** Role name of an administrator. */
    public static final String ROLE_ADMIN = "ADMINISTRATOR";

    private UserFactory() {
    }

    /**
     * Creates a user of the given role.
     *
     * @param role         role name, see the ROLE constants
     * @param userId       unique id
     * @param name         display name
     * @param email        login e-mail
     * @param passwordHash hashed password
     * @return a RegisteredUser or an Administrator
     */
    public static User create(String role, int userId, String name,
                              String email, String passwordHash) {
        // precondition
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }
        switch (role) {
            case ROLE_REGISTERED:
                return new RegisteredUser(userId, name, email, passwordHash);
            case ROLE_ADMIN:
                return new Administrator(userId, name, email, passwordHash);
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
}