package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.trialims.models.AttendanceRecord;
import com.trialims.models.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminAttendanceActivity extends BaseActivity {

    private TextView tvAdminAttendancePercent;
    private TextView tvAdminAttendanceTotal;
    private TextView tvAdminAttendancePresent;
    private TextView tvAdminAttendanceAbsent;
    private TextView tvAdminAttendanceLate;

    private TextView btnAdminMarkAllPresent;
    private TextView btnAdminClearMarks;
    private TextView btnAdminLockSubmit;
    private TextView tvStudentsEmpty;

    private final List<String> studentRows = new ArrayList<>();
    private ArrayAdapter<String> studentRowsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_attendance);
        enableEdgeToEdge(R.id.adminAttendanceRoot);

        tvAdminAttendancePercent = findViewById(R.id.tvAdminAttendancePercent);
        tvAdminAttendanceTotal = findViewById(R.id.tvAdminAttendanceTotal);
        tvAdminAttendancePresent = findViewById(R.id.tvAdminAttendancePresent);
        tvAdminAttendanceAbsent = findViewById(R.id.tvAdminAttendanceAbsent);
        tvAdminAttendanceLate = findViewById(R.id.tvAdminAttendanceLate);

        btnAdminMarkAllPresent = findViewById(R.id.btnAdminMarkAllPresent);
        btnAdminClearMarks = findViewById(R.id.btnAdminClearMarks);
        btnAdminLockSubmit = findViewById(R.id.btnAdminLockSubmit);
        tvStudentsEmpty = findViewById(R.id.tvAdminAttendanceStudentsEmpty);
        ListView studentsList = findViewById(R.id.listAdminAttendanceStudents);

        studentRowsAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, studentRows) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                TextView text = row.findViewById(android.R.id.text1);
                text.setTextColor(ContextCompat.getColor(AdminAttendanceActivity.this, android.R.color.white));
                text.setTextSize(16f);
                return row;
            }
        };
        studentsList.setAdapter(studentRowsAdapter);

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

        btnAdminMarkAllPresent.setOnClickListener(v -> Toast.makeText(this,
                "Mark-all needs selected course/batch context before submit.",
                Toast.LENGTH_SHORT).show());

        btnAdminClearMarks.setOnClickListener(v -> Toast.makeText(this,
                "Clear action requires selected attendance set context.",
                Toast.LENGTH_SHORT).show());

        btnAdminLockSubmit.setOnClickListener(v -> Toast.makeText(this,
                "Submit requires attendance form context (course, date, students).",
                Toast.LENGTH_SHORT).show());

        syncAttendanceStats();
    }

    private void syncAttendanceStats() {
        ((App) getApplication()).getApiService().listAttendanceRecords().enqueue(new Callback<List<AttendanceRecord>>() {
            @Override
            public void onResponse(Call<List<AttendanceRecord>> call, Response<List<AttendanceRecord>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                int present = 0;
                int absent = 0;
                int late = 0;
                int totalRecords = response.body().size();

                for (AttendanceRecord record : response.body()) {
                    String status = record.getStatus() == null ? "" : record.getStatus().trim().toLowerCase();
                    if ("present".equals(status)) {
                        present++;
                    } else if ("absent".equals(status)) {
                        absent++;
                    } else if ("late".equals(status)) {
                        late++;
                    }
                }

                if (totalRecords > 0) {
                    int pct = (int) Math.round((present * 100.0) / totalRecords);
                    tvAdminAttendancePercent.setText(pct + "%");
                }

                tvAdminAttendancePresent.setText(present + "\nPresent");
                tvAdminAttendanceAbsent.setText(absent + "\nAbsent");
                tvAdminAttendanceLate.setText(late + "\nLate");
            }

            @Override
            public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    tvStudentsEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                int totalStudents = 0;
                studentRows.clear();
                for (User user : response.body()) {
                    if (user.isStudent()) {
                        totalStudents++;
                        String username = safe(user.getUsername(), "Unknown");
                        String email = safe(user.getEmail(), "-");
                        studentRows.add(username + "\n" + email);
                    }
                }
                tvAdminAttendanceTotal.setText(totalStudents + "\nTotal");
                studentRowsAdapter.notifyDataSetChanged();
                tvStudentsEmpty.setVisibility(studentRows.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                tvStudentsEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
