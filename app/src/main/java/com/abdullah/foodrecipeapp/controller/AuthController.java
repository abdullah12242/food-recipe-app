package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.UserRepository;

/** Handles registration, login and role checks. */
public class AuthController {

    /** Shortest allowed password. */
    static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;

    /**
     * Creates the controller.
     *
     * @param users the user store, not null
     */
    public AuthController(UserRepository users) {
        this.users = users;
    }

    /**
     * Registers a new normal user.
     *
     * @param name     display name, not blank
     * @param email    e-mail, valid and not used yet
     * @param password plain password, at least 6 characters
     * @return the new user
     */
    public RegisteredUser register(String name, String email, String password) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Logs a user in.
     *
     * @param email    the e-mail
     * @param password the plain password
     * @return the logged-in user
     */
    public User login(String email, String password) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Checks whether a user has a role.
     *
     * @param user the user, may be null
     * @param role the wanted role name
     * @return true if the user has that role
     */
    public boolean authorize(User user, String role) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}