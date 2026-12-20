package com.abdullah.foodrecipeapp.service;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.FileStorage;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import java.util.List;
import java.util.function.Supplier;

/** Saves the data in a background thread whenever something has changed. */
public class AutoSaveService implements RecipeListener {

    /**
     * Creates the service. Nothing runs until start() is called.
     *
     * @param storage        where the data is saved, not null
     * @param recipes        gives the current recipes, not null
     * @param users          gives the current users, not null
     * @param intervalMillis time between two checks, greater than 0
     */
    public AutoSaveService(FileStorage storage, Supplier<List<Recipe>> recipes,
                           Supplier<List<User>> users, long intervalMillis) {
    }

    /** Remembers that the data changed and must be saved. */
    public void markDirty() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @return true if there are changes that are not saved yet */
    public boolean isDirty() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public void onRecipesChanged() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** @return true while the background thread is running */
    public boolean isRunning() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Starts the background thread. */
    public void start() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /**
     * Saves now if there are unsaved changes.
     *
     * @return true if nothing had to be saved or the save worked, false if it failed
     */
    public boolean saveNow() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    /** Stops the background thread and saves unsaved changes one last time. */
    public void stop() {
        throw new UnsupportedOperationException("not implemented yet");
    }
}