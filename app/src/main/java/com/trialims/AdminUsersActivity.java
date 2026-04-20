package com.trialims;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.trialims.models.PaginatedResponse;
import com.trialims.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersActivity extends BaseActivity {

    private View progressView;
    private TextView emptyView;
    private ArrayAdapter<String> adapter;
    private final List<String> rows = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);
        enableEdgeToEdge(R.id.adminUsersRoot);

        ImageView backButton = findViewById(R.id.btnBackUsers);
        ListView listUsers = findViewById(R.id.listUsers);
        progressView = findViewById(R.id.usersProgress);
        emptyView = findViewById(R.id.tvUsersEmpty);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        listUsers.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());

        loadUsers();
    }

    private void loadUsers() {
        showLoading(true);
        ((App) getApplication()).getApiService().listUsers().enqueue(new Callback<PaginatedResponse<User>>() {
            @Override
            public void onResponse(Call<PaginatedResponse<User>> call, Response<PaginatedResponse<User>> response) {
                showLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    showEmpty("Failed to load users (HTTP " + response.code() + ")");
                    return;
                }

                List<User> users = response.body().getResults();
                rows.clear();

                for (User user : users) {
                    String line = user.getDisplayName()
                            + " (" + safe(user.getUsername()) + ")\n"
                            + safe(user.getEmail())
                            + " • " + prettyRole(user.getRole())
                            + " • " + (user.isActive() ? "active" : "inactive");
                    rows.add(line);
                }

                adapter.notifyDataSetChanged();
                if (rows.isEmpty()) {
                    showEmpty("No users found");
                } else {
                    emptyView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<PaginatedResponse<User>> call, Throwable t) {
                showLoading(false);
                showEmpty("Network error while loading users");
                Toast.makeText(AdminUsersActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean loading) {
        progressView.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showEmpty(String message) {
        emptyView.setText(message);
        emptyView.setVisibility(View.VISIBLE);
    }

    private String prettyRole(String role) {
        if (User.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return "Admin";
        }
        return "Student";
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
    }
}
