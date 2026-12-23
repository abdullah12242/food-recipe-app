package com.abdullah.foodrecipeapp.view;

import androidx.appcompat.app.AppCompatActivity;
import com.abdullah.foodrecipeapp.AppContainer;
import com.abdullah.foodrecipeapp.RecipeApp;

/** Base class of all screens: gives access to the controllers and saves when the screen is hidden. */
public abstract class BaseActivity extends AppCompatActivity {

    /** @return the container with all controllers */
    protected AppContainer getContainer() {
        return ((RecipeApp) getApplication()).getContainer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // saves only if something changed, so the data is safe if the user swipes the app away
        getContainer().saveNow();
    }
}