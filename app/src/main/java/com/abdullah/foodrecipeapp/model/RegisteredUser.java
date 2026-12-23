package com.abdullah.foodrecipeapp.model;

import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/** A home cook who can submit, save and review recipes. */
public class RegisteredUser extends User {

    private String dietaryPreference = "";
    private final Set<Integer> favoriteRecipeIds = ConcurrentHashMap.newKeySet();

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

    /**
     * Saves a recipe to the favorites.
     *
     * @param recipeId id of the recipe
     * @return true if it was added, false if it was already a favorite
     */
    public boolean addFavorite(int recipeId) {
        return favoriteRecipeIds.add(recipeId);
    }

    /**
     * Removes a recipe from the favorites.
     *
     * @param recipeId id of the recipe
     * @return true if it was removed, false if it was not a favorite
     */
    public boolean removeFavorite(int recipeId) {
        return favoriteRecipeIds.remove(recipeId);
    }

    /**
     * Tells whether a recipe is a favorite.
     *
     * @param recipeId id of the recipe
     * @return true if it is a favorite
     */
    public boolean isFavorite(int recipeId) {
        return favoriteRecipeIds.contains(recipeId);
    }

    /** @return a sorted copy of the favorite recipe ids */
    public Set<Integer> getFavoriteRecipeIds() {
        return new TreeSet<>(favoriteRecipeIds);
    }

    @Override
    public String getRole() {
        return "REGISTERED_USER";
    }
}