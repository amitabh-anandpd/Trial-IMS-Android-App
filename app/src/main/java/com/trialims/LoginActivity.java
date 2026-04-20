package com.trialims;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import com.trialims.api.LoginRequest;
import com.trialims.api.LoginResponse;
import com.trialims.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {

    public static final String PREFS_AUTH = "ims_auth";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    public static final String KEY_ACCESS_TOKEN = "access_token";
    public static final String KEY_REFRESH_TOKEN = "refresh_token";
    public static final String KEY_ROLE = "role";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_USER_ID = "user_id";

    private boolean isAdminSelected = false;
    private boolean isStudentSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        enableEdgeToEdge(R.id.loginRoot);

        if (isLoggedIn()) {
            redirectToDashboard(getSavedRole());
            finish();
            return;
        }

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
            String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            loginButton.setEnabled(false);
            loginButton.setAlpha(0.7f);

            attemptLogin(username, password, username, false, loginButton);
        });
    }

    private void attemptLogin(String credential, String password, String originalInput, boolean fallbackAttempted,
                              Button loginButton) {
        LoginRequest request = new LoginRequest(credential, password);
        ((App) getApplication()).getApiService().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    if (response.code() == 401 && !fallbackAttempted) {
                        String fallbackUsername = deriveUsernameFromEmail(originalInput);
                        if (!fallbackUsername.isEmpty() && !fallbackUsername.equalsIgnoreCase(credential)) {
                            attemptLogin(fallbackUsername, password, originalInput, true, loginButton);
                            return;
                        }
                    }

                    loginButton.setEnabled(true);
                    loginButton.setAlpha(1f);
                    String serverMessage = extractServerMessage(response);
                    if (response.code() == 401) {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + serverMessage + " Check username/password in server DB.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Login failed: " + serverMessage,
                                Toast.LENGTH_LONG).show();
                    }
                    return;
                }

                LoginResponse loginResponse = response.body();
                long userId = loginResponse.getUserId();
                if (userId <= 0) {
                    loginButton.setEnabled(true);
                    loginButton.setAlpha(1f);
                    Toast.makeText(LoginActivity.this, "Login response missing user id", Toast.LENGTH_SHORT).show();
                    return;
                }

                String fallbackRole = isAdminSelected ? User.ROLE_ADMIN : User.ROLE_STUDENT;
                fetchUserAndCompleteLogin((int) userId, credential, password, fallbackRole, loginResponse, loginButton);
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUserAndCompleteLogin(int userId, String enteredUsername, String password, String fallbackRole,
                                           LoginResponse loginResponse, Button loginButton) {
        ((App) getApplication()).getApiService().getUserById(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                User user = response.body();

                String role = fallbackRole;
                String email = enteredUsername;
                String username = loginResponse.getUsername();

                if (user != null) {
                    if (user.getRole() != null && !user.getRole().trim().isEmpty()) {
                        role = user.getRole();
                    }
                    if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                        email = user.getEmail();
                    }
                    if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
                        username = user.getUsername();
                    }
                }

                requestJwtAndFinish(new LoginRequest(enteredUsername, password), loginResponse.getUserId(), role, email,
                        username, loginButton);
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                String role = fallbackRole;
                requestJwtAndFinish(new LoginRequest(enteredUsername, password), loginResponse.getUserId(), role,
                        enteredUsername, loginResponse.getUsername(), loginButton);
            }
        });
    }

    private void requestJwtAndFinish(LoginRequest request, long userId, String role, String email, String username,
                                     Button loginButton) {
        ((App) getApplication()).getApiService().obtainToken(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);

                String access = "";
                String refresh = "";
                if (response.isSuccessful() && response.body() != null) {
                    access = safeValue(response.body().getAccess());
                    refresh = safeValue(response.body().getRefresh());
                }

                saveSession(userId, access, refresh, role, email, username);
                redirectToDashboard(role);
                finish();
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);

                saveSession(userId, "", "", role, email, username);
                redirectToDashboard(role);
                finish();
            }
        });
    }

    private void saveSession(long userId, String accessToken, String refreshToken, String role, String email,
                             String username) {
        SharedPreferences prefs = getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_ACCESS_TOKEN, safeValue(accessToken))
                .putString(KEY_REFRESH_TOKEN, safeValue(refreshToken))
                .putString(KEY_ROLE, safeValue(role))
                .putString(KEY_EMAIL, safeValue(email))
                .putString(KEY_USERNAME, safeValue(username))
                .apply();
    }

    private boolean isLoggedIn() {
        SharedPreferences prefs = getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private String getSavedRole() {
        SharedPreferences prefs = getSharedPreferences(PREFS_AUTH, Context.MODE_PRIVATE);
        return prefs.getString(KEY_ROLE, User.ROLE_STUDENT);
    }

    private void redirectToDashboard(String role) {
        if (User.ROLE_ADMIN.equalsIgnoreCase(role)) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            return;
        }
        startActivity(new Intent(this, StudentHomeActivity.class));
    }

    private String safeValue(String value) {
        return value == null ? "" : value;
    }

    private String deriveUsernameFromEmail(String rawInput) {
        if (rawInput == null) {
            return "";
        }
        int atIndex = rawInput.indexOf('@');
        if (atIndex <= 0) {
            return "";
        }
        return rawInput.substring(0, atIndex).trim();
    }

    private String extractServerMessage(Response<?> response) {
        if (response == null) {
            return "Unknown error";
        }

        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                if (raw != null && !raw.trim().isEmpty()) {
                    JSONObject json = new JSONObject(raw);
                    if (json.has("detail")) {
                        return json.optString("detail", "Server rejected request");
                    }
                    return raw;
                }
            }
        } catch (Exception ignored) {
            // Fallback to generic code text if body is not JSON or cannot be parsed.
        }

        return "HTTP " + response.code();
    }
}
