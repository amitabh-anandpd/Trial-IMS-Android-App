package com.trialims;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.trialims.models.User;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileEditActivity extends BaseActivity {

    private EditText etFirstName;
    private EditText etLastName;
    private EditText etEmail;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_edit);
        enableEdgeToEdge(R.id.profileEditRoot);

        sessionManager = ((App) getApplication()).getSessionManager();

        ImageView back = findViewById(R.id.btnBackProfileEdit);
        etFirstName = findViewById(R.id.etProfileFirstName);
        etLastName = findViewById(R.id.etProfileLastName);
        etEmail = findViewById(R.id.etProfileEmail);
        Button save = findViewById(R.id.btnSaveProfile);

        back.setOnClickListener(v -> finish());
        save.setOnClickListener(v -> saveProfile(save));

        loadProfile();
    }

    private void loadProfile() {
        long userId = sessionManager == null ? -1L : sessionManager.getUserId();
        if (userId <= 0) {
            etEmail.setText(sessionManager == null ? "" : sessionManager.getEmail());
            return;
        }

        ((App) getApplication()).getApiService().getUserById((int) userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    etEmail.setText(sessionManager == null ? "" : sessionManager.getEmail());
                    return;
                }

                User user = response.body();
                etFirstName.setText(safe(user.getFirstName()));
                etLastName.setText(safe(user.getLastName()));
                etEmail.setText(safe(user.getEmail()));
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                etEmail.setText(sessionManager == null ? "" : sessionManager.getEmail());
            }
        });
    }

    private void saveProfile(Button saveButton) {
        String firstName = value(etFirstName);
        String lastName = value(etLastName);
        String email = value(etEmail);

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        long userId = sessionManager == null ? -1L : sessionManager.getUserId();
        if (userId <= 0) {
            Toast.makeText(this, "Session expired. Login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        saveButton.setEnabled(false);
        saveButton.setAlpha(0.7f);

        Map<String, Object> payload = new HashMap<>();
        payload.put("first_name", firstName);
        payload.put("last_name", lastName);
        payload.put("email", email);

        ((App) getApplication()).getApiService().patchUser((int) userId, payload).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                saveButton.setEnabled(true);
                saveButton.setAlpha(1f);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ProfileEditActivity.this, "Failed to save profile", Toast.LENGTH_SHORT).show();
                    return;
                }

                User updated = response.body();
                if (sessionManager != null) {
                    sessionManager.saveSession(
                            updated.getId() > 0 ? updated.getId() : userId,
                            sessionManager.getAccessToken(),
                            sessionManager.getRefreshToken(),
                            safe(updated.getRole()).isEmpty() ? sessionManager.getRole() : updated.getRole(),
                            safe(updated.getEmail()),
                            safe(updated.getUsername()).isEmpty() ? sessionManager.getUsername() : updated.getUsername()
                    );
                }

                Toast.makeText(ProfileEditActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                saveButton.setEnabled(true);
                saveButton.setAlpha(1f);
                Toast.makeText(ProfileEditActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String value(EditText editText) {
        if (editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
