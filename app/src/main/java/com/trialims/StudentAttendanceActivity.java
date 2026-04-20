package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

public class StudentAttendanceActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);
        enableEdgeToEdge(R.id.studentAttendanceRoot);

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navResults = findViewById(R.id.navResults);
        ImageView navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentHomeActivity.class));
            finish();
        });

        navResults.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentResultsActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }
}
