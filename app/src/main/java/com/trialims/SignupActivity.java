package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends BaseActivity {

    private boolean isAdminSelected = false;
    private boolean isStudentSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        enableEdgeToEdge(R.id.signupRoot);

        EditText usernameInput = findViewById(R.id.etSignupUsername);
        EditText emailInput = findViewById(R.id.etSignupEmail);
        EditText passwordInput = findViewById(R.id.etSignupPassword);
        EditText confirmInput = findViewById(R.id.etSignupConfirmPassword);
        Button studentButton = findViewById(R.id.btnSignupStudentMode);
        Button adminButton = findViewById(R.id.btnSignupAdminMode);
        Button createAccountButton = findViewById(R.id.btnCreateAccount);
        TextView goToLogin = findViewById(R.id.tvGoToLogin);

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

        createAccountButton.setOnClickListener(v -> {
            String username = valueOf(usernameInput);
            String email = valueOf(emailInput);
            String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();
            String confirmPassword = confirmInput.getText() == null ? "" : confirmInput.getText().toString();

            String validationMessage = validate(username, email, password, confirmPassword);
            if (!validationMessage.isEmpty()) {
                Toast.makeText(this, validationMessage, Toast.LENGTH_SHORT).show();
                return;
            }

            createAccountButton.setEnabled(false);
            createAccountButton.setAlpha(0.7f);

            Map<String, Object> payload = new HashMap<>();
            payload.put("username", username);
            payload.put("email", email);
            payload.put("password", password);
            payload.put("role", isAdminSelected ? "admin" : "student");

            ((App) getApplication()).getApiService().signup(payload).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    createAccountButton.setEnabled(true);
                    createAccountButton.setAlpha(1f);

                    if (!response.isSuccessful()) {
                        Toast.makeText(SignupActivity.this,
                                "Signup failed: " + extractServerMessage(response),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    Toast.makeText(SignupActivity.this,
                            "Account created. Please login.",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                    intent.putExtra("prefill_username", username);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    createAccountButton.setEnabled(true);
                    createAccountButton.setAlpha(1f);
                    Toast.makeText(SignupActivity.this,
                            "Network error: " + t.getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            });
        });

        goToLogin.setOnClickListener(v -> finish());
    }

    private String validate(String username, String email, String password, String confirmPassword) {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            return "All fields are required";
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Enter a valid email";
        }

        if (password.length() < 8) {
            return "Password must be at least 8 characters";
        }

        if (!password.equals(confirmPassword)) {
            return "Passwords do not match";
        }

        return "";
    }

    private String valueOf(EditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    private String extractServerMessage(Response<ResponseBody> response) {
        if (response == null) {
            return "Unknown error";
        }

        try {
            if (response.errorBody() == null) {
                return "HTTP " + response.code();
            }

            String raw = response.errorBody().string();
            if (raw == null || raw.trim().isEmpty()) {
                return "HTTP " + response.code();
            }

            JSONObject json = new JSONObject(raw);
            if (json.has("detail")) {
                return json.optString("detail", "Server rejected request");
            }

            Iterator<String> keys = json.keys();
            if (!keys.hasNext()) {
                return raw;
            }

            String firstKey = keys.next();
            Object value = json.opt(firstKey);
            if (value instanceof JSONArray) {
                JSONArray arr = (JSONArray) value;
                if (arr.length() > 0) {
                    return firstKey + ": " + arr.optString(0);
                }
            }
            return firstKey + ": " + String.valueOf(value);
        } catch (Exception ignored) {
            return "HTTP " + response.code();
        }
    }
}
