package com.abdullah.foodrecipeapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.exception.InvalidCredentialsException;
import com.abdullah.foodrecipeapp.model.User;

/** Login and registration screen (View). All rules are checked by AuthController. */
public class LoginActivity extends BaseActivity {

    private static final String KEY_REGISTER_MODE = "registerMode";

    private View nameLayout;
    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private TextView modeLabel;
    private TextView errorText;
    private TextView toggleText;
    private Button submitButton;
    private boolean registerMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getContainer().getSession().isLoggedIn()) {
            openHome();
            return;
        }
        setContentView(R.layout.activity_login);

        nameLayout = findViewById(R.id.nameLayout);
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        modeLabel = findViewById(R.id.modeLabel);
        errorText = findViewById(R.id.errorText);
        toggleText = findViewById(R.id.toggleText);
        submitButton = findViewById(R.id.submitButton);

        registerMode = savedInstanceState != null
                && savedInstanceState.getBoolean(KEY_REGISTER_MODE);
        submitButton.setOnClickListener(v -> onSubmit());
        toggleText.setOnClickListener(v -> {
            registerMode = !registerMode;
            showMode();
        });
        showMode();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_REGISTER_MODE, registerMode);
    }

    private void showMode() {
        nameLayout.setVisibility(registerMode ? View.VISIBLE : View.GONE);
        modeLabel.setText(registerMode ? "Create an account" : "Log in");
        submitButton.setText(registerMode ? "Register" : "Log in");
        toggleText.setText(registerMode
                ? "Already have an account? Log in" : "New here? Create an account");
        errorText.setVisibility(View.GONE);
    }

    private void onSubmit() {
        errorText.setVisibility(View.GONE);
        String email = emailInput.getText().toString();
        String password = passwordInput.getText().toString();
        try {
            if (registerMode) {
                String name = nameInput.getText().toString();
                getContainer().getAuth().register(name, email, password);
            }
            User user = getContainer().getAuth().login(email, password);
            getContainer().getSession().login(user);
            openHome();
        } catch (InvalidCredentialsException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void openHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}