package com.abdullah.foodrecipeapp.model;

/** An administrator who approves recipes and moderates the app. */
public class Administrator extends User {

    /**
     * Creates an administrator.
     *
     * @param userId       unique id
     * @param name         display name
     * @param email        login e-mail
     * @param passwordHash hashed password
     */
    public Administrator(int userId, String name, String email, String passwordHash) {
        super(userId, name, email, passwordHash);
    }

    @Override
    public String getRole() {
        return "ADMINISTRATOR";
    }
}