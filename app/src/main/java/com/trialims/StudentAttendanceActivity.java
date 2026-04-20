package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.trialims.models.AttendanceRecord;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentAttendanceActivity extends BaseActivity {

    private TextView tvAttendanceOverall;
    private TextView tvAttendancePresent;
    private TextView tvAttendanceAbsent;
    private TextView tvAttendanceLate;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);
        enableEdgeToEdge(R.id.studentAttendanceRoot);

        sessionManager = ((App) getApplication()).getSessionManager();

        tvAttendanceOverall = findViewById(R.id.tvAttendanceOverall);
        tvAttendancePresent = findViewById(R.id.tvAttendancePresent);
        tvAttendanceAbsent = findViewById(R.id.tvAttendanceAbsent);
        tvAttendanceLate = findViewById(R.id.tvAttendanceLate);

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navResults = findViewById(R.id.navResults);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentHomeActivity.class));
            finish();
        });

        navResults.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentResultsActivity.class));
            finish();
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentAttendanceActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        syncAttendanceFromServer();
    }

    private void syncAttendanceFromServer() {
        long userId = sessionManager == null ? -1L : sessionManager.getUserId();
        if (userId <= 0) {
            return;
        }

        ((App) getApplication()).getApiService().listAttendanceRecords().enqueue(new Callback<List<AttendanceRecord>>() {
            @Override
            public void onResponse(Call<List<AttendanceRecord>> call, Response<List<AttendanceRecord>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                int present = 0;
                int absent = 0;
                int late = 0;
                int total = 0;

                for (AttendanceRecord record : response.body()) {
                    if (record.getStudent() != userId) {
                        continue;
                    }
                    total++;

                    String status = record.getStatus() == null ? "" : record.getStatus().trim().toLowerCase();
                    if ("present".equals(status)) {
                        present++;
                    } else if ("absent".equals(status)) {
                        absent++;
                    } else if ("late".equals(status)) {
                        late++;
                    }
                }

                tvAttendancePresent.setText(String.valueOf(present));
                tvAttendanceAbsent.setText(String.valueOf(absent));
                tvAttendanceLate.setText(String.valueOf(late));

                if (total > 0) {
                    int overall = (int) Math.round((present * 100.0) / total);
                    tvAttendanceOverall.setText(overall + "%");
                }
            }

            @Override
            public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
            }
        });
    }
}
