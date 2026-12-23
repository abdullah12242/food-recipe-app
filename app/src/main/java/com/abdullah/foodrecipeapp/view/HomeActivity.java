package com.abdullah.foodrecipeapp.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.User;
import java.util.Optional;

/** Home screen after login. The recipe list will be added here in the next step. */
public class HomeActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Optional<User> current = getContainer().getSession().getCurrentUser();
        if (!current.isPresent()) {
            // for example the process was restarted by Android: the session is gone
            openLogin();
            return;
        }
        setContentView(R.layout.activity_home);

        TextView welcomeText = findViewById(R.id.welcomeText);
        TextView roleText = findViewById(R.id.roleText);
        Button logoutButton = findViewById(R.id.logoutButton);

        welcomeText.setText("Welcome, " + current.get().getName());
        roleText.setText("Role: " + current.get().getRole());
        logoutButton.setOnClickListener(v -> {
            getContainer().getSession().logout();
            openLogin();
        });
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}