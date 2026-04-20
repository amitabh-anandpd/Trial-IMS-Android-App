package com.trialims;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.trialims.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends BaseActivity {

    private TextView tvName;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        enableEdgeToEdge(R.id.profileRoot);

        tvName = findViewById(R.id.tvProfileName);
        tvUsername = findViewById(R.id.tvProfileUsername);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvRole = findViewById(R.id.tvProfileRole);
        Button btnLogout = findViewById(R.id.btnLogout);

        bindFromSession();
        fetchLatestProfile();

        btnLogout.setOnClickListener(v -> logout());
    }

    private void bindFromSession() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_AUTH, Context.MODE_PRIVATE);
        String savedUsername = prefs.getString(LoginActivity.KEY_USERNAME, "-");
        String savedEmail = prefs.getString(LoginActivity.KEY_EMAIL, "-");
        String savedRole = prefs.getString(LoginActivity.KEY_ROLE, "student");

        tvName.setText(savedUsername == null || savedUsername.trim().isEmpty() ? "User" : savedUsername);
        tvUsername.setText("Username: " + safeValue(savedUsername));
        tvEmail.setText("Email: " + safeValue(savedEmail));
        tvRole.setText("Role: " + prettyRole(savedRole));
    }

    private void fetchLatestProfile() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_AUTH, Context.MODE_PRIVATE);
        long userId = prefs.getLong(LoginActivity.KEY_USER_ID, -1L);
        if (userId <= 0) {
            return;
        }

        ((App) getApplication()).getApiService().getUserById((int) userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                User user = response.body();
                String username = safeValue(user.getUsername());
                String email = safeValue(user.getEmail());
                String role = safeValue(user.getRole());

                tvName.setText(username.isEmpty() ? "User" : username);
                tvUsername.setText("Username: " + (username.isEmpty() ? "-" : username));
                tvEmail.setText("Email: " + (email.isEmpty() ? "-" : email));
                tvRole.setText("Role: " + prettyRole(role));

                prefs.edit()
                        .putString(LoginActivity.KEY_USERNAME, username)
                        .putString(LoginActivity.KEY_EMAIL, email)
                        .putString(LoginActivity.KEY_ROLE, role)
                        .apply();
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Keep session values if server fetch fails.
            }
        });
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_AUTH, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String prettyRole(String role) {
        if (User.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return "Admin";
        }
        return "Student";
    }

    private String safeValue(String value) {
        return value == null ? "" : value.trim();
    }
}
