package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.trialims.api.ApiClient;
import com.trialims.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersActivity extends BaseActivity {

    private View progressView;
    private View skeletonView;
    private TextView emptyView;
    private Button retryButton;
    private Button prevButton;
    private Button nextButton;
    private TextView pageText;
    private ArrayAdapter<String> adapter;
    private final List<String> rows = new ArrayList<>();
    private final List<String> allRows = new ArrayList<>();

    private static final int PAGE_SIZE = 20;
    private int currentPage = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_users);
        enableEdgeToEdge(R.id.adminUsersRoot);

        ImageView backButton = findViewById(R.id.btnBackUsers);
        ListView listUsers = findViewById(R.id.listUsers);
        progressView = findViewById(R.id.usersProgress);
        skeletonView = findViewById(R.id.usersSkeleton);
        emptyView = findViewById(R.id.tvUsersEmpty);
        retryButton = findViewById(R.id.btnUsersRetry);
        prevButton = findViewById(R.id.btnUsersPrev);
        nextButton = findViewById(R.id.btnUsersNext);
        pageText = findViewById(R.id.tvUsersPage);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rows) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                TextView text = row.findViewById(android.R.id.text1);
                text.setTextColor(ContextCompat.getColor(AdminUsersActivity.this, android.R.color.white));
                text.setTextSize(15f);
                return row;
            }
        };
        listUsers.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());
        retryButton.setOnClickListener(v -> loadUsers());
        prevButton.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                applyPagination();
            }
        });
        nextButton.setOnClickListener(v -> {
            int totalPages = totalPages();
            if (currentPage < totalPages) {
                currentPage++;
                applyPagination();
            }
        });

        loadUsers();
    }

    private void loadUsers() {
        showLoading(true);
        ((App) getApplication()).getApiService().listUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                showLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    if (response.code() == 401 || response.code() == 403) {
                        handleAuthExpired("Manage Users");
                        return;
                    }
                    showEmpty("Failed to load users (HTTP " + response.code() + ")");
                    return;
                }

                List<User> users = response.body();
                allRows.clear();
                currentPage = 1;

                for (User user : users) {
                    String line = user.getDisplayName()
                            + " (" + safe(user.getUsername()) + ")\n"
                            + safe(user.getEmail())
                            + " • " + prettyRole(user.getRole())
                            + " • " + (user.isActive() ? "active" : "inactive");
                    allRows.add(line);
                }

                applyPagination();
                if (allRows.isEmpty()) {
                    showEmpty("No users found");
                } else {
                    emptyView.setVisibility(View.GONE);
                    retryButton.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                showLoading(false);
                showEmpty("Network error while loading users");
                retryButton.setVisibility(View.VISIBLE);
                Toast.makeText(AdminUsersActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean loading) {
        progressView.setVisibility(loading ? View.VISIBLE : View.GONE);
        skeletonView.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            retryButton.setVisibility(View.GONE);
        }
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

    private void applyPagination() {
        rows.clear();

        int start = Math.max(0, (currentPage - 1) * PAGE_SIZE);
        int end = Math.min(allRows.size(), start + PAGE_SIZE);
        if (start < end) {
            rows.addAll(allRows.subList(start, end));
        }

        adapter.notifyDataSetChanged();

        int totalPages = totalPages();
        pageText.setText("Page " + currentPage + "/" + totalPages);
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

    private int totalPages() {
        if (allRows.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil(allRows.size() / (double) PAGE_SIZE);
    }

    private void handleAuthExpired(String source) {
        ((App) getApplication()).getSessionManager().clearSession();
        ApiClient.clearCookies();
        Toast.makeText(this, source + " session expired. Please login again.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
