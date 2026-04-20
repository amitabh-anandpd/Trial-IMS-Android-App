package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.trialims.models.AttendanceRecord;
import com.trialims.models.ExamItem;
import com.trialims.models.GradeItem;
import com.trialims.models.User;

import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends BaseActivity {

    private TextView tvDate;
    private TextView tvAdminGreeting;
    private TextView tvAdminTotalStudents;
    private TextView tvAdminActiveExams;
    private TextView tvAdminAvgAttendance;
    private TextView tvAdminAvgGpa;

    private ProgressBar progressAdminDay1;
    private ProgressBar progressAdminDay2;
    private ProgressBar progressAdminDay3;
    private ProgressBar progressAdminDay4;
    private ProgressBar progressAdminDay5;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        enableEdgeToEdge(R.id.adminRoot);
        sessionManager = ((App) getApplication()).getSessionManager();

        initViews();
        setupData();
        syncDashboardFromServer();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tv_date);
        tvAdminGreeting = findViewById(R.id.tvAdminGreeting);
        tvAdminTotalStudents = findViewById(R.id.tvAdminTotalStudents);
        tvAdminActiveExams = findViewById(R.id.tvAdminActiveExams);
        tvAdminAvgAttendance = findViewById(R.id.tvAdminAvgAttendance);
        tvAdminAvgGpa = findViewById(R.id.tvAdminAvgGpa);

        progressAdminDay1 = findViewById(R.id.progressAdminDay1);
        progressAdminDay2 = findViewById(R.id.progressAdminDay2);
        progressAdminDay3 = findViewById(R.id.progressAdminDay3);
        progressAdminDay4 = findViewById(R.id.progressAdminDay4);
        progressAdminDay5 = findViewById(R.id.progressAdminDay5);

        ImageView navExams = findViewById(R.id.navExams);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navHome = findViewById(R.id.navHome);
        ImageView navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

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

        String username = sessionManager == null ? "Admin" : sessionManager.getUsername();
        if (username == null || username.trim().isEmpty()) {
            username = "Admin";
        }
        tvAdminGreeting.setText("Good Morning, " + username);
    }

    private void syncDashboardFromServer() {
        ((App) getApplication()).getApiService().listUsers().enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                int students = 0;
                for (User user : response.body()) {
                    if (user.isStudent()) {
                        students++;
                    }
                }
                tvAdminTotalStudents.setText(String.valueOf(students));
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listExams().enqueue(new Callback<List<ExamItem>>() {
            @Override
            public void onResponse(Call<List<ExamItem>> call, Response<List<ExamItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                int active = 0;
                for (ExamItem exam : response.body()) {
                    if (exam.isPublished()) {
                        active++;
                    }
                }
                if (active == 0) {
                    active = response.body().size();
                }
                tvAdminActiveExams.setText(String.valueOf(active));
            }

            @Override
            public void onFailure(Call<List<ExamItem>> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listGrades().enqueue(new Callback<List<GradeItem>>() {
            @Override
            public void onResponse(Call<List<GradeItem>> call, Response<List<GradeItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                double sum = 0;
                int count = 0;
                for (GradeItem grade : response.body()) {
                    if (grade.getGradePoints() != null) {
                        sum += grade.getGradePoints();
                        count++;
                    }
                }

                if (count > 0) {
                    tvAdminAvgGpa.setText(String.format(Locale.getDefault(), "%.2f", sum / count));
                }
            }

            @Override
            public void onFailure(Call<List<GradeItem>> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listAttendanceRecords().enqueue(new Callback<List<AttendanceRecord>>() {
            @Override
            public void onResponse(Call<List<AttendanceRecord>> call, Response<List<AttendanceRecord>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                List<AttendanceRecord> items = response.body();
                int present = 0;
                for (AttendanceRecord item : items) {
                    if ("present".equalsIgnoreCase(item.getStatus())) {
                        present++;
                    }
                }

                if (!items.isEmpty()) {
                    int pct = (int) Math.round((present * 100.0) / items.size());
                    tvAdminAvgAttendance.setText(pct + "%");
                }

                bindWeeklyBars(items);
            }

            @Override
            public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
            }
        });
    }

    private void bindWeeklyBars(List<AttendanceRecord> records) {
        Map<String, int[]> byDate = new HashMap<>();
        for (AttendanceRecord item : records) {
            String date = item.getAttendanceDate();
            if (date == null || date.trim().isEmpty()) {
                continue;
            }

            int[] agg = byDate.containsKey(date) ? byDate.get(date) : new int[] {0, 0};
            agg[0]++;
            if ("present".equalsIgnoreCase(item.getStatus())) {
                agg[1]++;
            }
            byDate.put(date, agg);
        }

        List<LocalDate> dates = new ArrayList<>();
        for (String raw : byDate.keySet()) {
            try {
                dates.add(LocalDate.parse(raw));
            } catch (Exception ignored) {
            }
        }

        Collections.sort(dates);
        while (dates.size() > 5) {
            dates.remove(0);
        }

        int[] values = new int[] {0, 0, 0, 0, 0};
        int offset = 5 - dates.size();
        for (int i = 0; i < dates.size(); i++) {
            String key = dates.get(i).toString();
            int[] agg = byDate.get(key);
            if (agg != null && agg[0] > 0) {
                values[offset + i] = (int) Math.round((agg[1] * 100.0) / agg[0]);
            }
        }

        progressAdminDay1.setProgress(values[0]);
        progressAdminDay2.setProgress(values[1]);
        progressAdminDay3.setProgress(values[2]);
        progressAdminDay4.setProgress(values[3]);
        progressAdminDay5.setProgress(values[4]);
    }
}
