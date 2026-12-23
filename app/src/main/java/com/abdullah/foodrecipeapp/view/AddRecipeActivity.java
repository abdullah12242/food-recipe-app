package com.abdullah.foodrecipeapp.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.Categories;
import com.abdullah.foodrecipeapp.model.Category;
import com.abdullah.foodrecipeapp.model.Recipe;
import com.abdullah.foodrecipeapp.model.RecipeBuilder;
import com.abdullah.foodrecipeapp.model.RegisteredUser;
import com.abdullah.foodrecipeapp.model.User;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

/** Screen to write and submit a new recipe (View). The recipe is built with RecipeBuilder. */
public class AddRecipeActivity extends BaseActivity {

    private static final int SECONDS_PER_MINUTE = 60;

    private User user;
    private TextInputEditText titleInput;
    private TextInputEditText servingsInput;
    private Spinner categorySpinner;
    private LinearLayout ingredientRows;
    private LinearLayout stepRows;
    private TextView errorText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        user = getContainer().getSession().getCurrentUser().orElse(null);
        if (user == null) {
            openLogin();
            return;
        }
        if (!(user instanceof RegisteredUser)) {
            showMessage("Only registered users can add recipes");
            finish();
            return;
        }
        setContentView(R.layout.activity_add_recipe);
        setupToolbar(findViewById(R.id.toolbar), "New recipe", true);

        titleInput = findViewById(R.id.titleInput);
        servingsInput = findViewById(R.id.servingsInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        ingredientRows = findViewById(R.id.ingredientRows);
        stepRows = findViewById(R.id.stepRows);
        errorText = findViewById(R.id.errorText);

        List<String> names = new ArrayList<>();
        for (Category category : Categories.all()) {
            names.add(category.getName());
        }
        categorySpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));

        addRow(ingredientRows, R.layout.item_ingredient_row);
        addRow(stepRows, R.layout.item_step_row);
        findViewById(R.id.addIngredientButton)
                .setOnClickListener(v -> addRow(ingredientRows, R.layout.item_ingredient_row));
        findViewById(R.id.addStepButton)
                .setOnClickListener(v -> addRow(stepRows, R.layout.item_step_row));
        findViewById(R.id.submitButton).setOnClickListener(v -> onSubmit());
    }

    private void addRow(LinearLayout container, int layout) {
        View row = getLayoutInflater().inflate(layout, container, false);
        row.findViewById(R.id.removeButton).setOnClickListener(v -> container.removeView(row));
        container.addView(row);
    }

    private void onSubmit() {
        errorText.setVisibility(View.GONE);
        try {
            Recipe recipe = buildRecipe();
            getContainer().getRecipes().submitRecipe(user.getUserId(), recipe);
            showMessage("Recipe sent for review");
            finish();
        } catch (RuntimeException e) {
            errorText.setText(e.getMessage());
            errorText.setVisibility(View.VISIBLE);
        }
    }

    private Recipe buildRecipe() {
        RecipeBuilder builder = new RecipeBuilder(
                getContainer().getRecipes().nextRecipeId(), user.getUserId())
                .title(textOf(titleInput))
                .servings(parseWholeNumber(textOf(servingsInput), "Servings"));

        for (int i = 0; i < ingredientRows.getChildCount(); i++) {
            View row = ingredientRows.getChildAt(i);
            String name = textOf(row, R.id.ingredientName);
            String quantity = textOf(row, R.id.ingredientQuantity);
            String unit = textOf(row, R.id.ingredientUnit);
            if (name.isEmpty() && quantity.isEmpty() && unit.isEmpty()) {
                continue;
            }
            builder.addIngredient(name, parseNumber(quantity, "Quantity"), unit);
        }
        for (int i = 0; i < stepRows.getChildCount(); i++) {
            View row = stepRows.getChildAt(i);
            String instruction = textOf(row, R.id.stepInstruction);
            String minutes = textOf(row, R.id.stepTimer);
            if (instruction.isEmpty() && minutes.isEmpty()) {
                continue;
            }
            int timerMinutes = minutes.isEmpty() ? 0 : parseWholeNumber(minutes, "Timer");
            builder.addStep(instruction, timerMinutes * SECONDS_PER_MINUTE);
        }

        Recipe recipe = builder.build();
        Category category = Categories.all().get(categorySpinner.getSelectedItemPosition());
        recipe.setCategoryId(category.getCategoryId());
        return recipe;
    }

    private static String textOf(TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private static String textOf(View row, int id) {
        return textOf((TextView) row.findViewById(id));
    }

    private static int parseWholeNumber(String text, String field) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number", e);
        }
    }

    private static double parseNumber(String text, String field) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number", e);
        }
    }
}