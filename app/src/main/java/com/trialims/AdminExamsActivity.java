package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.trialims.models.ExamItem;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminExamsActivity extends BaseActivity {

    private TextView tvAdminExamTag1;
    private TextView tvAdminExamTitle1;
    private TextView tvAdminExamMeta1;
    private TextView tvAdminExamTag2;
    private TextView tvAdminExamTitle2;
    private TextView tvAdminExamMeta2;
    private TextView tvAdminExamTag3;
    private TextView tvAdminExamTitle3;
    private TextView tvAdminExamMeta3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_exams);
        enableEdgeToEdge(R.id.adminExamsRoot);

        tvAdminExamTag1 = findViewById(R.id.tvAdminExamTag1);
        tvAdminExamTitle1 = findViewById(R.id.tvAdminExamTitle1);
        tvAdminExamMeta1 = findViewById(R.id.tvAdminExamMeta1);
        tvAdminExamTag2 = findViewById(R.id.tvAdminExamTag2);
        tvAdminExamTitle2 = findViewById(R.id.tvAdminExamTitle2);
        tvAdminExamMeta2 = findViewById(R.id.tvAdminExamMeta2);
        tvAdminExamTag3 = findViewById(R.id.tvAdminExamTag3);
        tvAdminExamTitle3 = findViewById(R.id.tvAdminExamTitle3);
        tvAdminExamMeta3 = findViewById(R.id.tvAdminExamMeta3);

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminAttendanceActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        syncExamsFromServer();
    }

    private void syncExamsFromServer() {
        ((App) getApplication()).getApiService().listExams().enqueue(new Callback<List<ExamItem>>() {
            @Override
            public void onResponse(Call<List<ExamItem>> call, Response<List<ExamItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                List<ExamItem> exams = new ArrayList<>(response.body());
                exams.sort(Comparator.comparing(AdminExamsActivity.this::sortKey));

                bindCard(exams, 0, tvAdminExamTag1, tvAdminExamTitle1, tvAdminExamMeta1);
                bindCard(exams, 1, tvAdminExamTag2, tvAdminExamTitle2, tvAdminExamMeta2);
                bindCard(exams, 2, tvAdminExamTag3, tvAdminExamTitle3, tvAdminExamMeta3);
            }

            @Override
            public void onFailure(Call<List<ExamItem>> call, Throwable t) {
            }
        });
    }

    private void bindCard(List<ExamItem> exams, int index, TextView tag, TextView title, TextView meta) {
        if (index < 0 || index >= exams.size()) {
            tag.setText("UPCOMING");
            title.setText("No scheduled exam");
            meta.setText("Schedule pending");
            return;
        }

        ExamItem exam = exams.get(index);
        tag.setText(safe(exam.getExamType(), "EXAM").toUpperCase(Locale.getDefault()));
        title.setText(safe(exam.getTitle(), "Untitled Exam"));
        meta.setText(formatDate(exam.getScheduledOn()) + "  •  course " + exam.getCourse());
    }

    private String sortKey(ExamItem exam) {
        String raw = exam.getScheduledOn();
        if (raw == null || raw.trim().isEmpty()) {
            return "9999-12-31T00:00:00Z";
        }
        return raw;
    }

    private String formatDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Date TBD";
        }
        try {
            OffsetDateTime dt = OffsetDateTime.parse(raw);
            return DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault()).format(dt);
        } catch (Exception ignored) {
            return raw;
        }
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
