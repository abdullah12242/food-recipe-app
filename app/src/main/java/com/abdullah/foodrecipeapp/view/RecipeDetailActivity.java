package com.abdullah.foodrecipeapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.Categories;
import com.abdullah.foodrecipeapp.model.Ingredient;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeStatus;
import com.abdullah.foodrecipeapp.model.RecipeStep;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.Review;
import com.abdullah.foodrecipeapp.model.User;
import com.abdullah.foodrecipeapp.repository.RecipeListener;
import com.abdullah.foodrecipeapp.util.TextFormat;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Locale;

/**
 * Shows one recipe (View). It is an Observer of the recipes: reviews, favorites and
 * decisions made elsewhere refresh the screen automatically.
 */
public class RecipeDetailActivity extends BaseActivity implements RecipeListener {

    /** Intent extra with the id of the recipe to show. */
    public static final String EXTRA_RECIPE_ID = "recipeId";

    private static final String KEY_SERVINGS = "servings";
    private static final int MAX_SERVINGS = 50;
    private static final int MAX_STARS = 5;

    private User user;
    private int recipeId;
    private int currentServings;

    private TextView titleText;
    private TextView statusBadge;
    private TextView metaText;
    private TextView ratingText;
    private TextView rejectionText;
    private TextView servingsText;
    private TextView reviewedNote;
    private View rejectionCard;
    private View adminBar;
    private View reviewForm;
    private Button servingsMinus;
    private Button servingsPlus;
    private Button favoriteButton;
    private LinearLayout ingredientsContainer;
    private LinearLayout stepsContainer;
    private LinearLayout reviewsContainer;
    private RatingBar ratingBar;
    private TextInputEditText commentInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = getContainer().getSession().getCurrentUser().orElse(null);
        if (user == null) {
            openLogin();
            return;
        }
        recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);
        currentServings = savedInstanceState == null ? 0 : savedInstanceState.getInt(KEY_SERVINGS);
        setContentView(R.layout.activity_recipe_detail);
        bindViews();
        setupToolbar(findViewById(R.id.toolbar), "Recipe", true);
        setupListeners();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SERVINGS, currentServings);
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

    private void bindViews() {
        titleText = findViewById(R.id.titleText);
        statusBadge = findViewById(R.id.statusBadge);
        metaText = findViewById(R.id.metaText);
        ratingText = findViewById(R.id.ratingText);
        rejectionText = findViewById(R.id.rejectionText);
        servingsText = findViewById(R.id.servingsText);
        reviewedNote = findViewById(R.id.reviewedNote);
        rejectionCard = findViewById(R.id.rejectionCard);
        adminBar = findViewById(R.id.adminBar);
        reviewForm = findViewById(R.id.reviewForm);
        servingsMinus = findViewById(R.id.servingsMinus);
        servingsPlus = findViewById(R.id.servingsPlus);
        favoriteButton = findViewById(R.id.favoriteButton);
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
        stepsContainer = findViewById(R.id.stepsContainer);
        reviewsContainer = findViewById(R.id.reviewsContainer);
        ratingBar = findViewById(R.id.ratingBar);
        commentInput = findViewById(R.id.commentInput);
    }

    private void setupListeners() {
        servingsMinus.setOnClickListener(v -> changeServings(-1));
        servingsPlus.setOnClickListener(v -> changeServings(1));
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        findViewById(R.id.submitReviewButton).setOnClickListener(v -> submitReview());
        findViewById(R.id.approveButton).setOnClickListener(v -> approve());
        findViewById(R.id.rejectButton).setOnClickListener(v -> askRejectionReason());
    }

    private void changeServings(int delta) {
        int next = currentServings + delta;
        if (next >= 1 && next <= MAX_SERVINGS) {
            currentServings = next;
            refresh();
        }
    }

    private void refresh() {
        Recipe recipe;
        try {
            recipe = getContainer().getRecipes().getRecipeFor(user, recipeId);
        } catch (RuntimeException e) {
            handleError(e);
            finish();
            return;
        }
        if (currentServings == 0) {
            currentServings = recipe.getServings();
        }
        boolean registered = user instanceof RegisteredUser;
        boolean published = recipe.getStatus() == RecipeStatus.PUBLISHED;
        showHeader(recipe);
        showIngredientsAndSteps(recipe);
        showActions(recipe, registered, published);
        showReviews(recipe, registered, published);
    }

    private void showHeader(Recipe recipe) {
        titleText.setText(recipe.getTitle());
        metaText.setText(Categories.nameOf(recipe.getCategoryId())
                + "  •  original recipe serves " + recipe.getServings());
        int count = recipe.getReviews().size();
        ratingText.setText(count == 0 ? "No reviews yet"
                : String.format(Locale.US, "★ %.1f  (%d reviews)", recipe.getAvgRating(), count));

        if (recipe.getStatus() == RecipeStatus.PUBLISHED) {
            statusBadge.setVisibility(View.GONE);
        } else {
            StatusStyle.apply(statusBadge, recipe.getStatus());
            statusBadge.setVisibility(View.VISIBLE);
        }
        boolean rejected = recipe.getStatus() == RecipeStatus.REJECTED
                && !recipe.getRejectionReason().isEmpty();
        rejectionCard.setVisibility(rejected ? View.VISIBLE : View.GONE);
        rejectionText.setText("Rejected: " + recipe.getRejectionReason());

        servingsText.setText(String.valueOf(currentServings));
        servingsMinus.setEnabled(currentServings > 1);
        servingsPlus.setEnabled(currentServings < MAX_SERVINGS);
    }

    private void showIngredientsAndSteps(Recipe recipe) {
        ingredientsContainer.removeAllViews();
        for (Ingredient ingredient : recipe.scaleServings(currentServings)) {
            String unit = ingredient.getUnit() == null || ingredient.getUnit().isEmpty()
                    ? "" : " " + ingredient.getUnit();
            addLine(ingredientsContainer,
                    TextFormat.quantity(ingredient.getQuantity()) + unit + "  " + ingredient.getName());
        }
        stepsContainer.removeAllViews();
        for (RecipeStep step : recipe.getSteps()) {
            String timer = step.getTimerSeconds() > 0
                    ? "\nTimer: " + TextFormat.duration(step.getTimerSeconds()) : "";
            addLine(stepsContainer, step.getStepNo() + ". " + step.getInstruction() + timer);
        }
    }

    private void showActions(Recipe recipe, boolean registered, boolean published) {
        boolean canFavorite = registered && published;
        favoriteButton.setVisibility(canFavorite ? View.VISIBLE : View.GONE);
        if (canFavorite) {
            favoriteButton.setText(getContainer().getFavorites().isFavorite(user, recipeId)
                    ? "Remove from favorites" : "Save to favorites");
        }
        boolean canDecide = getContainer().getSession().isAdmin()
                && recipe.getStatus() == RecipeStatus.PENDING_REVIEW;
        adminBar.setVisibility(canDecide ? View.VISIBLE : View.GONE);
    }

    private void showReviews(Recipe recipe, boolean registered, boolean published) {
        reviewsContainer.removeAllViews();
        if (recipe.getReviews().isEmpty()) {
            addLine(reviewsContainer, "No reviews yet.");
        }
        for (Review review : recipe.getReviews()) {
            View item = getLayoutInflater().inflate(R.layout.item_review, reviewsContainer, false);
            String name = getContainer().getUserRepository().findById(review.getUserId())
                    .map(User::getName).orElse("Former user");
            ((TextView) item.findViewById(R.id.reviewerName)).setText(name);
            ((TextView) item.findViewById(R.id.reviewStars)).setText(stars(review.getStars()));
            TextView comment = item.findViewById(R.id.reviewComment);
            comment.setText(review.getComment());
            comment.setVisibility(review.getComment().isEmpty() ? View.GONE : View.VISIBLE);
            reviewsContainer.addView(item);
        }
        boolean reviewed = registered && published
                && getContainer().getReviews().hasReviewed(user.getUserId(), recipeId);
        reviewForm.setVisibility(registered && published && !reviewed ? View.VISIBLE : View.GONE);
        reviewedNote.setVisibility(reviewed ? View.VISIBLE : View.GONE);
    }

    private static String stars(int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < MAX_STARS; i++) {
            builder.append(i < count ? "★" : "☆");
        }
        return builder.toString();
    }

    private void addLine(LinearLayout container, String text) {
        TextView line = new TextView(this);
        line.setText(text);
        line.setTextSize(16);
        line.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        line.setPadding(0, dp(4), 0, dp(4));
        container.addView(line);
    }

    private void toggleFavorite() {
        try {
            getContainer().getFavorites().toggleFavorite(user, recipeId);
        } catch (RuntimeException e) {
            handleError(e);
        }
    }

    private void submitReview() {
        String comment = commentInput.getText() == null ? "" : commentInput.getText().toString();
        try {
            getContainer().getReviews().addReview(
                    user.getUserId(), recipeId, (int) ratingBar.getRating(), comment);
            commentInput.setText("");
            ratingBar.setRating(0);
        } catch (RuntimeException e) {
            handleError(e);
        }
    }

    private void approve() {
        try {
            getContainer().getAdmin().approveRecipe(user, recipeId);
            showMessage("Recipe published");
            finish();
        } catch (RuntimeException e) {
            handleError(e);
        }
    }

    private void askRejectionReason() {
        EditText input = new EditText(this);
        input.setHint("Reason for the rejection");
        FrameLayout holder = new FrameLayout(this);
        holder.setPadding(dp(24), dp(8), dp(24), 0);
        holder.addView(input);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Reject recipe")
                .setView(holder)
                .setPositiveButton("Reject", (dialog, which) -> reject(input.getText().toString()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void reject(String reason) {
        try {
            getContainer().getAdmin().rejectRecipe(user, recipeId, reason);
            showMessage("Recipe rejected");
            finish();
        } catch (RuntimeException e) {
            handleError(e);
        }
    }
}