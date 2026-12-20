package com.abdullah.foodrecipeapp.service;

import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.FileStorage;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Saves the data in a background thread whenever something has changed.
 *
 * <p>Thread safety: the dirty flag is an AtomicBoolean, the executor field is guarded by
 * "this", and the actual saving is guarded by a separate lock so that the periodic task
 * and the final save in stop() never write at the same time.
 */
public class AutoSaveService implements RecipeListener {

    private static final Logger LOGGER = Logger.getLogger(AutoSaveService.class.getName());
    private static final long STOP_WAIT_SECONDS = 5;

    private final FileStorage storage;
    private final Supplier<List<Recipe>> recipes;
    private final Supplier<List<User>> users;
    private final long intervalMillis;
    private final AtomicBoolean dirty = new AtomicBoolean(false);
    private final Object saveLock = new Object();
    private ScheduledExecutorService executor;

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
        if (storage == null || recipes == null || users == null) {
            throw new IllegalArgumentException("Storage and data suppliers are required");
        }
        if (intervalMillis <= 0) {
            throw new IllegalArgumentException("Interval must be greater than 0");
        }
        this.storage = storage;
        this.recipes = recipes;
        this.users = users;
        this.intervalMillis = intervalMillis;
    }

    /** Remembers that the data changed and must be saved. Cheap and safe from any thread. */
    public void markDirty() {
        dirty.set(true);
    }

    /** @return true if there are changes that are not saved yet */
    public boolean isDirty() {
        return dirty.get();
    }

    /** Observer callback: any change of the recipes marks the data as dirty. */
    @Override
    public void onRecipesChanged() {
        markDirty();
    }

    /** @return true while the background thread is running */
    public synchronized boolean isRunning() {
        return executor != null;
    }

    /**
     * Starts the background thread.
     *
     * @throws IllegalStateException if it is already running
     */
    public synchronized void start() {
        if (executor != null) {
            throw new IllegalStateException("Autosave is already running");
        }
        executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "autosave");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleWithFixedDelay(this::saveNow, intervalMillis, intervalMillis,
                TimeUnit.MILLISECONDS);
        LOGGER.log(Level.INFO, "Autosave started, every {0} ms", intervalMillis);
    }

    /**
     * Saves now if there are unsaved changes. A failure never escapes, because an
     * exception inside a scheduled task would silently cancel all later runs.
     *
     * @return true if nothing had to be saved or the save worked, false if it failed
     */
    public boolean saveNow() {
        synchronized (saveLock) {
            if (!dirty.getAndSet(false)) {
                return true;
            }
            try {
                storage.saveRecipes(recipes.get());
                storage.saveUsers(users.get());
                return true;
            } catch (RuntimeException e) {
                dirty.set(true);
                LOGGER.log(Level.SEVERE, "Autosave failed, will try again", e);
                return false;
            }
        }
    }

    /** Stops the background thread and saves unsaved changes one last time. */
    public void stop() {
        ScheduledExecutorService toStop;
        synchronized (this) {
            toStop = executor;
            executor = null;
        }
        if (toStop != null) {
            toStop.shutdown();
            try {
                if (!toStop.awaitTermination(STOP_WAIT_SECONDS, TimeUnit.SECONDS)) {
                    LOGGER.log(Level.WARNING, "Autosave thread did not stop in time");
                    toStop.shutdownNow();
                }
            } catch (InterruptedException e) {
                LOGGER.log(Level.WARNING, "Interrupted while stopping autosave", e);
                toStop.shutdownNow();
                Thread.currentThread().interrupt();
            }
            LOGGER.log(Level.INFO, "Autosave stopped");
        }
        saveNow();
    }
}