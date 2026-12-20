package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import java.io.File;
import java.util.List;

/** Saves and loads recipes and users as JSON files in one folder. */
public class FileStorage {

    /** File name of the recipes file. */
    static final String RECIPES_FILE = "recipes.json";
    /** File name of the users file. */
    static final String USERS_FILE = "users.json";

    private final File directory;

    /**
     * Creates a storage that works inside the given folder.
     *
     * @param directory folder for the data files, not null
     */
    public FileStorage(File directory) {
        this.directory = directory;
    }

    /** @param recipes recipes to save */
    public void saveRecipes(List<Recipe> recipes) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @return saved recipes, or an empty list if nothing was saved yet */
    public List<Recipe> loadRecipes() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @param users users to save */
    public void saveUsers(List<User> users) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @return saved users, or an empty list if nothing was saved yet */
    public List<User> loadUsers() {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
