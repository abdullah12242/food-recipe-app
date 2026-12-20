package com.abdullah.foodrecipeapp.controller;

import com.abdullah.foodrecipeapp.exception.InvalidCredentialsException;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.UserRepository;
import com.abdullah.foodrecipeapp.util.PasswordHasher;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Handles registration, login and role checks. */
public class AuthController {

    /** Shortest allowed password. */
    static final int MIN_PASSWORD_LENGTH = 6;

    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());
    private static final String EMAIL_PATTERN = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final UserRepository users;

    /**
     * Creates the controller.
     *
     * @param users the user store, not null
     */
    public AuthController(UserRepository users) {
        if (users == null) {
            throw new IllegalArgumentException("User store must not be null");
        }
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
    public synchronized RegisteredUser register(String name, String email, String password) {
        // preconditions
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        if (email == null || !email.trim().matches(EMAIL_PATTERN)) {
            throw new IllegalArgumentException("E-mail is not valid");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must have at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        if (users.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("E-mail is already registered");
        }

        RegisteredUser user = new RegisteredUser(
                users.nextId(), name.trim(), email.trim(), PasswordHasher.hash(password));
        users.add(user);
        LOGGER.log(Level.INFO, "Registered user {0}", user.getUserId());

        // postcondition
        assert users.findByEmail(email).isPresent();
        return user;
    }

    /**
     * Logs a user in. The same error is used for an unknown e-mail and a wrong
     * password, so an attacker cannot find out which e-mails exist.
     *
     * @param email    the e-mail
     * @param password the plain password
     * @return the logged-in user
     * @throws InvalidCredentialsException if the e-mail or password is wrong
     */
    public User login(String email, String password) {
        Optional<User> found = users.findByEmail(email);
        if (!found.isPresent()
                || !PasswordHasher.verify(password, found.get().getPasswordHash())) {
            LOGGER.log(Level.WARNING, "Failed login attempt");
            throw new InvalidCredentialsException("Wrong e-mail or password");
        }
        LOGGER.log(Level.INFO, "User {0} logged in", found.get().getUserId());
        return found.get();
    }

    /**
     * Checks whether a user has a role.
     *
     * @param user the user, may be null
     * @param role the wanted role name
     * @return true if the user has that role
     */
    public boolean authorize(User user, String role) {
        return user != null && role != null && role.equals(user.getRole());
    }
}