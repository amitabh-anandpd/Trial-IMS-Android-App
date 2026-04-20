package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import com.trialims.api.LoginRequest;
import com.trialims.api.LoginResponse;
import com.trialims.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {

    private boolean isAdminSelected = false;
    private boolean isStudentSelected = true;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        enableEdgeToEdge(R.id.loginRoot);
        sessionManager = ((App) getApplication()).getSessionManager();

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
        TextView signupLink = findViewById(R.id.tvGoToSignup);

        String prefillUsername = getIntent().getStringExtra("prefill_username");
        if (prefillUsername != null && !prefillUsername.trim().isEmpty()) {
            usernameInput.setText(prefillUsername.trim());
            passwordInput.requestFocus();
        }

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

        signupLink.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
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
        requestJwtAndFinish(request, userId, role, email, username, loginButton, false);
    }

    private void requestJwtAndFinish(LoginRequest request, long userId, String role, String email, String username,
                                     Button loginButton, boolean fallbackAttempted) {
        Call<LoginResponse> tokenCall = fallbackAttempted
                ? ((App) getApplication()).getApiService().obtainTokenFallback(request)
                : ((App) getApplication()).getApiService().obtainToken(request);

        tokenCall.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (!fallbackAttempted && response.code() == 404) {
                    requestJwtAndFinish(request, userId, role, email, username, loginButton, true);
                    return;
                }

                if (fallbackAttempted && response.code() == 404) {
                    loginButton.setEnabled(true);
                    loginButton.setAlpha(1f);
                    // Backend is running session auth without JWT routes.
                    saveSession(userId, "", "", role, email, username);
                    Toast.makeText(LoginActivity.this,
                            "Logged in using session auth",
                            Toast.LENGTH_SHORT).show();
                    redirectToDashboard(role);
                    finish();
                    return;
                }

                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginActivity.this,
                            "Login incomplete: token issue (" + extractServerMessage(response) + ")",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                String access = safeValue(response.body().getAccess());
                String refresh = safeValue(response.body().getRefresh());

                if (access.isEmpty()) {
                    Toast.makeText(LoginActivity.this,
                            "Login incomplete: missing access token. Please contact server admin.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                saveSession(userId, access, refresh, role, email, username);
                redirectToDashboard(role);
                finish();
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                loginButton.setEnabled(true);
                loginButton.setAlpha(1f);
                Toast.makeText(LoginActivity.this,
                        "Login incomplete: unable to obtain access token",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveSession(long userId, String accessToken, String refreshToken, String role, String email,
                             String username) {
        sessionManager.saveSession(userId, accessToken, refreshToken, role, email, username);
    }

    private boolean isLoggedIn() {
        return sessionManager != null && sessionManager.isLoggedIn();
    }

    private String getSavedRole() {
        if (sessionManager == null) {
            return User.ROLE_STUDENT;
        }
        return sessionManager.getRole();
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
