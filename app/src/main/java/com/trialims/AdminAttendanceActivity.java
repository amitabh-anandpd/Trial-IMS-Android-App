package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

public class AdminAttendanceActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_attendance);
        enableEdgeToEdge(R.id.adminAttendanceRoot);

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navExams = findViewById(R.id.navExams);
        ImageView navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

        navExams.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminExamsActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }
}
