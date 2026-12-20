package com.abdullah.foodrecipeapp.repository;

import com.abdullah.foodrecipeapp.exception.StorageException;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Saves and loads recipes and users as JSON files in one folder. */
public class FileStorage {

    /** File name of the recipes file. */
    static final String RECIPES_FILE = "recipes.json";
    /** File name of the users file. */
    static final String USERS_FILE = "users.json";

    private static final Logger LOGGER = Logger.getLogger(FileStorage.class.getName());

    private final File directory;

    /**
     * Creates a storage that works inside the given folder.
     *
     * @param directory folder for the data files, not null
     */
    public FileStorage(File directory) {
        if (directory == null) {
            throw new IllegalArgumentException("Folder must not be null");
        }
        this.directory = directory;
    }

    /**
     * Saves all recipes, replacing the old file.
     *
     * @param recipes recipes to save
     */
    public synchronized void saveRecipes(List<Recipe> recipes) {
        writeText(RECIPES_FILE, RecipeJsonMapper.toJson(recipes));
        LOGGER.log(Level.INFO, "Saved {0} recipes", recipes.size());
    }

    /**
     * Loads all saved recipes.
     *
     * @return saved recipes, or an empty list if nothing was saved yet
     */
    public synchronized List<Recipe> loadRecipes() {
        return load(RECIPES_FILE, RecipeJsonMapper::fromJson);
    }

    /**
     * Saves all users, replacing the old file.
     *
     * @param users users to save
     */
    public synchronized void saveUsers(List<User> users) {
        writeText(USERS_FILE, UserJsonMapper.toJson(users));
        LOGGER.log(Level.INFO, "Saved {0} users", users.size());
    }

    /**
     * Loads all saved users.
     *
     * @return saved users, or an empty list if nothing was saved yet
     */
    public synchronized List<User> loadUsers() {
        return load(USERS_FILE, UserJsonMapper::fromJson);
    }

    private <T> List<T> load(String fileName, Function<String, List<T>> parser) {
        File file = new File(directory, fileName);
        if (!file.exists()) {
            LOGGER.log(Level.INFO, "{0} not found, starting empty", fileName);
            return new ArrayList<>();
        }
        try {
            String text = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            List<T> items = parser.apply(text);
            LOGGER.log(Level.INFO, "Loaded {0} items from {1}", new Object[] {items.size(), fileName});
            return items;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read " + fileName, e);
            throw new StorageException("Could not read " + fileName, e);
        } catch (StorageException e) {
            LOGGER.log(Level.WARNING, fileName + " is damaged", e);
            throw e;
        }
    }

    /** Writes to a temporary file first, so a crash never leaves a half-written data file. */
    private void writeText(String fileName, String text) {
        if (!directory.exists() && !directory.mkdirs()) {
            throw new StorageException("Cannot create folder: " + directory);
        }
        File target = new File(directory, fileName);
        File temp = new File(directory, fileName + ".tmp");
        try {
            Files.write(temp.toPath(), text.getBytes(StandardCharsets.UTF_8));
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not write " + fileName, e);
            throw new StorageException("Could not write " + fileName, e);
        }
    }
}