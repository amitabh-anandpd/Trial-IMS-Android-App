package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StudentHomeActivity extends BaseActivity {

    private TextView tvGreeting;
    private TextView tvDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);
        enableEdgeToEdge(R.id.studentRoot);

        initViews();
        setupData();
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tv_greeting);
        tvDate = findViewById(R.id.tv_date);

        ImageView navResults = findViewById(R.id.navResults);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navProfile = findViewById(R.id.navProfile);

        navResults.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentResultsActivity.class));
            finish();
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentAttendanceActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void setupData() {
        String studentName = "Alex";
        tvGreeting.setText(String.format(getString(R.string.good_morning), studentName));

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));
    }
}

