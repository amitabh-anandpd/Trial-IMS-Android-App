package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends BaseActivity {

    private boolean isAdminSelected = false;
    private boolean isStudentSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        enableEdgeToEdge(R.id.loginRoot);

        EditText usernameInput = findViewById(R.id.etUsername);
        EditText passwordInput = findViewById(R.id.etPassword);
        Button studentButton = findViewById(R.id.btnStudentMode);
        Button adminButton = findViewById(R.id.btnAdminMode);
        Button loginButton = findViewById(R.id.btnLogin);

        studentButton.setOnClickListener(v -> {
            isStudentSelected = true;
            isAdminSelected = false;
            studentButton.setAlpha(1f);
            adminButton.setAlpha(0.6f);
        });

        adminButton.setOnClickListener(v -> {
            isStudentSelected = false;
            isAdminSelected = true;
            adminButton.setAlpha(1f);
            studentButton.setAlpha(0.6f);
        });

        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText() == null ? "" : usernameInput.getText().toString().trim();
            String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isAdminSelected) {
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, StudentHomeActivity.class));
            }
            finish();
        });
    }
}
