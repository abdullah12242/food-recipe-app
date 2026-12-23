package com.abdullah.foodrecipeapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.controller.RecipeController;
import com.abdullah.foodrecipeapp.model.Categories;
import com.abdullah.foodrecipeapp.model.Category;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Collections;
import java.util.List;

/**
 * Main list screen (View). One class shows four lists, chosen by EXTRA_MODE:
 * all published recipes with search, the favorites, the own recipes and,
 * for administrators, the recipes that wait for review.
 * It is an Observer: when the recipes change, the list refreshes itself.
 */
public class HomeActivity extends BaseActivity implements RecipeListener {

    /** Intent extra that selects the list. */
    public static final String EXTRA_MODE = "mode";
    /** All published recipes with search and category filter (default). */
    public static final String MODE_ALL = "all";
    /** The favorites of the user. */
    public static final String MODE_FAVORITES = "favorites";
    /** The recipes written by the user, in every status. */
    public static final String MODE_MINE = "mine";
    /** Recipes that wait for the decision of an administrator. */
    public static final String MODE_PENDING = "pending";

    private static final String KEY_CATEGORY = "category";

    private User user;
    private String mode;
    private int selectedCategory = RecipeController.ALL_CATEGORIES;
    private RecipeAdapter adapter;
    private TextInputEditText searchInput;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = getContainer().getSession().getCurrentUser().orElse(null);
        if (user == null) {
            // for example Android restarted the process: the session is gone
            openLogin();
            return;
        }
        String requested = getIntent().getStringExtra(EXTRA_MODE);
        mode = requested == null ? MODE_ALL : requested;
        if (savedInstanceState != null) {
            selectedCategory = savedInstanceState.getInt(KEY_CATEGORY,
                    RecipeController.ALL_CATEGORIES);
        }
        setContentView(R.layout.activity_home);

        boolean mainList = MODE_ALL.equals(mode);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setupToolbar(toolbar, titleForMode(), !mainList);
        if (mainList) {
            toolbar.setSubtitle(user.getName());
            setupMenu(toolbar);
        }

        emptyText = findViewById(R.id.emptyText);
        searchInput = findViewById(R.id.searchInput);
        boolean showStatus = MODE_MINE.equals(mode) || MODE_PENDING.equals(mode);
        adapter = new RecipeAdapter(showStatus, this::openRecipe);
        RecyclerView list = findViewById(R.id.recipeList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.searchPanel).setVisibility(mainList ? View.VISIBLE : View.GONE);
        if (mainList) {
            setupSearch();
            setupCategoryChips();
        }

        ExtendedFloatingActionButton addButton = findViewById(R.id.addButton);
        boolean canAdd = mainList && user instanceof RegisteredUser;
        addButton.setVisibility(canAdd ? View.VISIBLE : View.GONE);
        addButton.setOnClickListener(v -> startActivity(new Intent(this, AddRecipeActivity.class)));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CATEGORY, selectedCategory);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (user == null) {
            return;
        }
        getContainer().getRecipeRepository().addListener(this);
        refresh();
    }

    @Override
    protected void onStop() {
        super.onStop();
        getContainer().getRecipeRepository().removeListener(this);
    }

    /** Observer callback: may arrive on any thread, so the refresh runs on the UI thread. */
    @Override
    public void onRecipesChanged() {
        runOnUiThread(this::refresh);
    }

    private String titleForMode() {
        switch (mode) {
            case MODE_FAVORITES:
                return "Favorites";
            case MODE_MINE:
                return "My recipes";
            case MODE_PENDING:
                return "Pending recipes";
            default:
                return "Recipes";
        }
    }

    private void setupMenu(MaterialToolbar toolbar) {
        toolbar.inflateMenu(R.menu.menu_home);
        Menu menu = toolbar.getMenu();
        boolean admin = getContainer().getSession().isAdmin();
        menu.findItem(R.id.action_favorites).setVisible(!admin);
        menu.findItem(R.id.action_mine).setVisible(!admin);
        menu.findItem(R.id.action_notifications).setVisible(!admin);
        menu.findItem(R.id.action_pending).setVisible(admin);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_favorites) {
                openMode(MODE_FAVORITES);
            } else if (id == R.id.action_mine) {
                openMode(MODE_MINE);
            } else if (id == R.id.action_pending) {
                openMode(MODE_PENDING);
            } else if (id == R.id.action_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
            } else if (id == R.id.action_logout) {
                getContainer().getSession().logout();
                openLogin();
            } else {
                return false;
            }
            return true;
        });
    }

    private void openMode(String newMode) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra(EXTRA_MODE, newMode);
        startActivity(intent);
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // not needed
            }

            @Override
            public void afterTextChanged(Editable s) {
                refresh();
            }
        });
    }

    private void setupCategoryChips() {
        ChipGroup group = findViewById(R.id.categoryChips);
        addChip(group, "All", RecipeController.ALL_CATEGORIES);
        for (Category category : Categories.all()) {
            addChip(group, category.getName(), category.getCategoryId());
        }
        group.setOnCheckedStateChangeListener((g, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = g.findViewById(checkedIds.get(0));
                selectedCategory = (Integer) chip.getTag();
                refresh();
            }
        });
    }

    private void addChip(ChipGroup group, String label, int categoryId) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip, group, false);
        chip.setText(label);
        chip.setTag(categoryId);
        chip.setId(View.generateViewId());
        chip.setChecked(categoryId == selectedCategory);
        group.addView(chip);
    }

    private void refresh() {
        List<Recipe> recipes;
        try {
            recipes = loadRecipes();
        } catch (RuntimeException e) {
            handleError(e);
            recipes = Collections.emptyList();
        }
        adapter.setItems(recipes);
        emptyText.setText(emptyMessage());
        emptyText.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<Recipe> loadRecipes() {
        switch (mode) {
            case MODE_FAVORITES:
                return getContainer().getFavorites().getFavorites(user);
            case MODE_MINE:
                return getContainer().getRecipes().getMyRecipes(user.getUserId());
            case MODE_PENDING:
                return getContainer().getAdmin().getPendingRecipes(user);
            default:
                return getContainer().getRecipes().searchRecipes(queryText(), selectedCategory);
        }
    }

    private String queryText() {
        return searchInput.getText() == null ? "" : searchInput.getText().toString();
    }

    private String emptyMessage() {
        switch (mode) {
            case MODE_FAVORITES:
                return "No favorites yet.\nOpen a recipe and tap \"Save to favorites\".";
            case MODE_MINE:
                return "You have not submitted any recipes yet.";
            case MODE_PENDING:
                return "No recipes are waiting for review.";
            default:
                return queryText().trim().isEmpty() && selectedCategory
                        == RecipeController.ALL_CATEGORIES
                        ? "No recipes have been published yet." : "No recipes match your search.";
        }
    }

    private void openRecipe(Recipe recipe) {
        Intent intent = new Intent(this, RecipeDetailActivity.class);
        intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.getRecipeId());
        startActivity(intent);
    }
}