package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminDashboardActivity extends BaseActivity {

    private TextView tvDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        enableEdgeToEdge(R.id.adminRoot);

        initViews();
        setupData();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tv_date);

        ImageView navExams = findViewById(R.id.navExams);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navProfile = findViewById(R.id.navProfile);

        navExams.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminExamsActivity.class));
            finish();
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminAttendanceActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private void setupData() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));
    }
}
