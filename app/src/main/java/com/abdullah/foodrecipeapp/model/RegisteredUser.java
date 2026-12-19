package com.abdullah.foodrecipeapp.model;
/** A home cook who can submit, save and review recipes. */
public class RegisteredUser extends User {

    private String dietaryPreference = "";

    /**
     * Creates a registered user.
     *
     * @param userId       unique id
     * @param name         display name
     * @param email        login e-mail
     * @param passwordHash hashed password
     */
    public RegisteredUser(int userId, String name, String email, String passwordHash) {
        super(userId, name, email, passwordHash);
    }

    /** @return dietary preference such as "vegetarian" */
    public String getDietaryPreference() {
        return dietaryPreference;
    }

    /** @param dietaryPreference the new preference */
    public void setDietaryPreference(String dietaryPreference) {
        this.dietaryPreference = dietaryPreference;
    }

    @Override
    public String getRole() {
        return "REGISTERED_USER";
    }
}