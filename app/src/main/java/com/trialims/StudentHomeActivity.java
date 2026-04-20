package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.trialims.models.AttendanceRecord;
import com.trialims.models.ExamItem;
import com.trialims.models.GradeItem;
import com.trialims.models.User;

import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentHomeActivity extends BaseActivity {

    private TextView tvGreeting;
    private TextView tvDate;
    private TextView tvHomeGpa;
    private TextView tvHomeUpcomingCount;
    private TextView tvHomeOverallAttendance;
    private TextView tvNextExamTag;
    private TextView tvNextExamTitle;
    private TextView tvNextExamDate;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);
        enableEdgeToEdge(R.id.studentRoot);

        sessionManager = ((App) getApplication()).getSessionManager();

        initViews();
        setupData();
        syncFromServer();
    }

    private void initViews() {
        tvGreeting = findViewById(R.id.tv_greeting);
        tvDate = findViewById(R.id.tv_date);
        tvHomeGpa = findViewById(R.id.tvHomeGpa);
        tvHomeUpcomingCount = findViewById(R.id.tvHomeUpcomingCount);
        tvHomeOverallAttendance = findViewById(R.id.tvHomeOverallAttendance);
        tvNextExamTag = findViewById(R.id.tvNextExamTag);
        tvNextExamTitle = findViewById(R.id.tvNextExamTitle);
        tvNextExamDate = findViewById(R.id.tvNextExamDate);

        ImageView navResults = findViewById(R.id.navResults);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navHome = findViewById(R.id.navHome);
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
    }

    private void setupData() {
        String studentName = sessionManager == null ? "Student" : safe(sessionManager.getUsername(), "Student");
        tvGreeting.setText(String.format(getString(R.string.good_morning), studentName));

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));
    }

    private void syncFromServer() {
        long userId = sessionManager == null ? -1L : sessionManager.getUserId();
        if (userId <= 0) {
            return;
        }

        ((App) getApplication()).getApiService().getUserById((int) userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                tvGreeting.setText(String.format(getString(R.string.good_morning), response.body().getDisplayName()));
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listGrades().enqueue(new Callback<List<GradeItem>>() {
            @Override
            public void onResponse(Call<List<GradeItem>> call, Response<List<GradeItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                List<GradeItem> mine = filterGradesByStudent(response.body(), userId);
                double avgGpa = averageGradePoints(mine);
                if (avgGpa > 0) {
                    tvHomeGpa.setText(String.format(Locale.getDefault(), "%.2f", avgGpa));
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

                List<AttendanceRecord> mine = filterAttendanceByStudent(response.body(), userId);
                int total = mine.size();
                int present = 0;

                for (AttendanceRecord item : mine) {
                    if ("present".equalsIgnoreCase(item.getStatus())) {
                        present++;
                    }
                }

                if (total > 0) {
                    int pct = (int) Math.round((present * 100.0) / total);
                    tvHomeOverallAttendance.setText(pct + "%");
                }
            }

            @Override
            public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
            }
        });

        ((App) getApplication()).getApiService().listExams().enqueue(new Callback<List<ExamItem>>() {
            @Override
            public void onResponse(Call<List<ExamItem>> call, Response<List<ExamItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                List<ExamItem> exams = response.body();
                List<ExamItem> upcoming = new ArrayList<>();
                OffsetDateTime now = OffsetDateTime.now();

                for (ExamItem exam : exams) {
                    OffsetDateTime when = parseDateTime(exam.getScheduledOn());
                    if (when != null && when.isAfter(now)) {
                        upcoming.add(exam);
                    }
                }

                tvHomeUpcomingCount.setText(String.valueOf(upcoming.size()));

                ExamItem nearest = nearestExam(upcoming);
                if (nearest != null) {
                    tvNextExamTitle.setText(safe(nearest.getTitle(), "Upcoming Exam"));
                    tvNextExamTag.setText(safe(nearest.getExamType(), "EXAM").toUpperCase(Locale.getDefault()));
                    tvNextExamDate.setText(formatDateTime(nearest.getScheduledOn()));
                }
            }

            @Override
            public void onFailure(Call<List<ExamItem>> call, Throwable t) {
            }
        });
    }

    private List<GradeItem> filterGradesByStudent(List<GradeItem> all, long userId) {
        List<GradeItem> result = new ArrayList<>();
        for (GradeItem grade : all) {
            if (grade.getStudent() == userId) {
                result.add(grade);
            }
        }
        return result;
    }

    private List<AttendanceRecord> filterAttendanceByStudent(List<AttendanceRecord> all, long userId) {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord item : all) {
            if (item.getStudent() == userId) {
                result.add(item);
            }
        }
        return result;
    }

    private double averageGradePoints(List<GradeItem> grades) {
        double sum = 0;
        int count = 0;
        for (GradeItem grade : grades) {
            if (grade.getGradePoints() != null) {
                sum += grade.getGradePoints();
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return sum / count;
    }

    private ExamItem nearestExam(List<ExamItem> exams) {
        ExamItem nearest = null;
        OffsetDateTime nearestTime = null;
        for (ExamItem exam : exams) {
            OffsetDateTime current = parseDateTime(exam.getScheduledOn());
            if (current == null) {
                continue;
            }
            if (nearestTime == null || current.isBefore(nearestTime)) {
                nearest = exam;
                nearestTime = current;
            }
        }
        return nearest;
    }

    private OffsetDateTime parseDateTime(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String formatDateTime(String raw) {
        OffsetDateTime when = parseDateTime(raw);
        if (when == null) {
            return "Schedule pending";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a", Locale.getDefault());
        return formatter.format(when);
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}

