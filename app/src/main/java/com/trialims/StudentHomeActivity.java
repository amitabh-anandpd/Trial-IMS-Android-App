package com.trialims;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Student Home Screen Activity
 * Displays student dashboard with attendance, stats, and upcoming exams
 */
public class StudentHomeActivity extends BaseActivity {

    private TextView tvGreeting;
    private TextView tvDate;
    private LinearLayout tabHome, tabResults, tabAttendance, tabProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        initViews();
        setupBottomNavigation();
        setupData();
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tv_greeting);
        tvDate = findViewById(R.id.tv_date);

        // Bottom Navigation
        tabHome = findViewById(R.id.tab_home);
        tabResults = findViewById(R.id.tab_results);
        tabAttendance = findViewById(R.id.tab_attendance);
        tabProfile = findViewById(R.id.tab_profile);
    }

    private void setupBottomNavigation() {
        tabHome.setSelected(true);

        tabHome.setOnClickListener(v -> {
            // Already on home
        });

        tabResults.setOnClickListener(v -> {
            // Navigate to Student Results Activity
            // Intent intent = new Intent(this, StudentResultsActivity.class);
            // startActivity(intent);
        });

        tabAttendance.setOnClickListener(v -> {
            // Navigate to Student Attendance Activity
            // Intent intent = new Intent(this, StudentAttendanceActivity.class);
            // startActivity(intent);
        });

        tabProfile.setOnClickListener(v -> {
            // Navigate to Profile Activity
        });
    }

    private void setupData() {
        // Set greeting
        String studentName = "Alex"; // Get from shared preferences or database
        tvGreeting.setText(String.format(getString(R.string.good_morning), studentName));

        // Set current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));

        // Setup stat cards
        setupStatCards();

        // Setup attendance ring
        // ProgressRingView progressRing = findViewById(R.id.progress_ring);
        // progressRing.setProgress(94);

        // Setup notifications
        // You would typically load this from a database or API
    }

    private void setupStatCards() {
        // In a real app, you would dynamically create or populate stat cards
        // with data from your data source (Room DB, Retrofit API, etc.)
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this screen
    }
}

