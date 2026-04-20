package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends BaseActivity {

    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstances) {
        super.onCreate(savedInstances);
        setContentView(R.layout.activity_main);
        enableEdgeToEdge(R.id.mainRoot);

        searchInput = findViewById(R.id.etQuickSearch);

        MaterialButton studentButton = findViewById(R.id.btnStudentDashboard);
        MaterialButton adminButton = findViewById(R.id.btnAdminDashboard);
        MaterialButton quickGoButton = findViewById(R.id.btnQuickGo);

        studentButton.setOnClickListener(v -> openStudentDashboard());
        adminButton.setOnClickListener(v -> openAdminDashboard());
        quickGoButton.setOnClickListener(v -> handleQuickSearch());
    }

    private void handleQuickSearch() {
        String query = searchInput.getText() == null ? "" : searchInput.getText().toString().trim().toLowerCase();

        if (query.isEmpty()) {
            Toast.makeText(this, "Type a destination, e.g. student or admin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (query.contains("student") || query.contains("results")) {
            openStudentDashboard();
            return;
        }

        if (query.contains("attendance")) {
            startActivity(new Intent(MainActivity.this, StudentAttendanceActivity.class));
            return;
        }

        if (query.contains("admin") || query.contains("settings") || query.contains("course") || query.contains("admission") || query.contains("exam")) {
            openAdminDashboard();
            return;
        }

        Toast.makeText(this, "No direct match. Try 'student' or 'admin'.", Toast.LENGTH_SHORT).show();
    }

    private void openStudentDashboard() {
        startActivity(new Intent(MainActivity.this, StudentHomeActivity.class));
    }

    private void openAdminDashboard() {
        startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
    }
}
