package com.abdullah.foodrecipeapp.view;

import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.abdullah.foodrecipeapp.AppContainer;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.RecipeApp;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Base class of all screens: shared helpers and saving when the screen is hidden. */
public abstract class BaseActivity extends AppCompatActivity {

    private static final Logger LOGGER = Logger.getLogger(BaseActivity.class.getName());

    /** @return the container with all controllers */
    protected AppContainer getContainer() {
        return ((RecipeApp) getApplication()).getContainer();
    }

    /**
     * Sets the title of a toolbar and, if wanted, a back arrow that closes the screen.
     *
     * @param toolbar  the toolbar of the screen
     * @param title    the title
     * @param showBack true to show the back arrow
     */
    protected void setupToolbar(MaterialToolbar toolbar, String title, boolean showBack) {
        toolbar.setTitle(title);
        if (showBack) {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    /**
     * Shows the message of a failed action to the user and writes it to the log.
     *
     * @param e the exception thrown by a controller
     */
    protected void handleError(RuntimeException e) {
        LOGGER.log(Level.WARNING, "Action failed", e);
        showMessage(e.getMessage() == null ? "Something went wrong" : e.getMessage());
    }

    /** @param message a short text shown to the user */
    protected void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    /** Opens the login screen and clears all other screens. */
    protected void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Converts density-independent pixels to pixels.
     *
     * @param value size in dp
     * @return size in pixels
     */
    protected int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // saves only if something changed, so the data is safe if the user swipes the app away
        getContainer().saveNow();
    }
}