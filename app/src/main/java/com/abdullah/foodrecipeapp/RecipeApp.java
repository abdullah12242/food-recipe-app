package com.abdullah.foodrecipeapp;

import android.app.Application;

/** Application class: builds the AppContainer once, when the app process starts. */
public class RecipeApp extends Application {

    private static final long AUTOSAVE_INTERVAL_MILLIS = 30_000;

    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(getFilesDir(), AUTOSAVE_INTERVAL_MILLIS);
        container.start();
    }

    /** @return the container that holds all controllers and repositories */
    public AppContainer getContainer() {
        return container;
    }
}