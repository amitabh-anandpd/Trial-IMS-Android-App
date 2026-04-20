package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.trialims.api.ApiClient;
import com.trialims.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends BaseActivity {

    private TextView tvName;
    private TextView tvUsername;
    private TextView tvEmail;
    private TextView tvRole;
    private Button btnEditProfile;
    private Button btnManageUsers;
    private Button btnReports;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        enableEdgeToEdge(R.id.profileRoot);
        sessionManager = ((App) getApplication()).getSessionManager();

        tvName = findViewById(R.id.tvProfileName);
        tvUsername = findViewById(R.id.tvProfileUsername);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvRole = findViewById(R.id.tvProfileRole);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnReports = findViewById(R.id.btnReports);
        Button btnLogout = findViewById(R.id.btnLogout);

        bindFromSession();
        fetchLatestProfile();

        btnEditProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileEditActivity.class)));
        btnManageUsers.setOnClickListener(v -> startActivity(new Intent(this, AdminUsersActivity.class)));
        btnReports.setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));
        btnLogout.setOnClickListener(v -> logout());
    }

    private void bindFromSession() {
        String savedUsername = sessionManager == null ? "-" : sessionManager.getUsername();
        String savedEmail = sessionManager == null ? "-" : sessionManager.getEmail();
        String savedRole = sessionManager == null ? User.ROLE_STUDENT : sessionManager.getRole();

        tvName.setText(savedUsername == null || savedUsername.trim().isEmpty() ? "User" : savedUsername);
        tvUsername.setText("Username: " + safeValue(savedUsername));
        tvEmail.setText("Email: " + safeValue(savedEmail));
        tvRole.setText("Role: " + prettyRole(savedRole));
        btnManageUsers.setVisibility(User.ROLE_ADMIN.equalsIgnoreCase(savedRole) ? Button.VISIBLE : Button.GONE);
    }

    private void fetchLatestProfile() {
        if (sessionManager == null) {
            return;
        }

        long userId = sessionManager.getUserId();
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
                btnManageUsers.setVisibility(User.ROLE_ADMIN.equalsIgnoreCase(role) ? Button.VISIBLE : Button.GONE);

                sessionManager.saveSession(
                    user.getId() > 0 ? user.getId() : userId,
                    sessionManager.getAccessToken(),
                    sessionManager.getRefreshToken(),
                    role,
                    email,
                    username
                );
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Keep session values if server fetch fails.
            }
        });
    }

    private void logout() {
        if (sessionManager != null) {
            sessionManager.clearSession();
        }
        ApiClient.clearCookies();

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
