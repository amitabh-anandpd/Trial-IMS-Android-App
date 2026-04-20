package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.trialims.models.ExamItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminExamsActivity extends BaseActivity {

    private static final Set<String> ALLOWED_EXAM_TYPES = Set.of("marks", "grade", "custom");
    private static final Set<String> ALLOWED_EVALUATION_METHODS = Set.of("gpa", "cce", "cwa", "standard");

    private TextView tvAdminExamTag1;
    private TextView tvAdminExamTitle1;
    private TextView tvAdminExamMeta1;
    private TextView tvAdminExamTag2;
    private TextView tvAdminExamTitle2;
    private TextView tvAdminExamMeta2;
    private TextView tvAdminExamTag3;
    private TextView tvAdminExamTitle3;
    private TextView tvAdminExamMeta3;
    private EditText etExamTitle;
    private EditText etExamCourseId;
    private EditText etExamType;
    private EditText etExamEvaluationMethod;
    private EditText etExamScheduledOn;
    private EditText etExamMaxMarks;
    private EditText etExamPassingMarks;
    private CheckBox cbExamPublished;
    private TextView tvExamCreateStatus;
    private Button btnCreateExam;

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
        etExamTitle = findViewById(R.id.etExamTitle);
        etExamCourseId = findViewById(R.id.etExamCourseId);
        etExamType = findViewById(R.id.etExamType);
        etExamEvaluationMethod = findViewById(R.id.etExamEvaluationMethod);
        etExamScheduledOn = findViewById(R.id.etExamScheduledOn);
        etExamMaxMarks = findViewById(R.id.etExamMaxMarks);
        etExamPassingMarks = findViewById(R.id.etExamPassingMarks);
        cbExamPublished = findViewById(R.id.cbExamPublished);
        tvExamCreateStatus = findViewById(R.id.tvExamCreateStatus);
        btnCreateExam = findViewById(R.id.btnCreateExam);

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navExams = findViewById(R.id.navExams);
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

        navExams.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminExamsActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnCreateExam.setOnClickListener(v -> createExam());

        syncExamsFromServer();
    }

    private void createExam() {
        String title = safe(etExamTitle.getText() == null ? null : etExamTitle.getText().toString(), "");
        String courseRaw = safe(etExamCourseId.getText() == null ? null : etExamCourseId.getText().toString(), "");

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter exam title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (courseRaw.isEmpty()) {
            Toast.makeText(this, "Enter course id", Toast.LENGTH_SHORT).show();
            return;
        }

        btnCreateExam.setEnabled(false);
        tvExamCreateStatus.setText("Resolving course...");

        resolveCourseId(courseRaw, new CourseIdResolver() {
            @Override
            public void onResolved(long courseId) {
                submitExamCreateRequest(title, courseId);
            }

            @Override
            public void onError(String message) {
                btnCreateExam.setEnabled(true);
                tvExamCreateStatus.setText(message);
            }
        });
    }

    private void submitExamCreateRequest(String title, long courseId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("course", courseId);

        String examType = normalizeExamType(safe(etExamType.getText() == null ? null : etExamType.getText().toString(), ""));
        String evalMethod = normalizeEvaluationMethod(safe(etExamEvaluationMethod.getText() == null ? null : etExamEvaluationMethod.getText().toString(), ""));
        payload.put("exam_type", examType);
        payload.put("evaluation_method", evalMethod);
        payload.put("is_published", cbExamPublished.isChecked());

        String scheduledOnRaw = safe(etExamScheduledOn.getText() == null ? null : etExamScheduledOn.getText().toString(), "");
        String scheduledOn = normalizeScheduledOn(scheduledOnRaw);
        if (!scheduledOnRaw.isEmpty() && scheduledOn.isEmpty()) {
            btnCreateExam.setEnabled(true);
            Toast.makeText(this, "Scheduled date must be YYYY-MM-DD or ISO datetime", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!scheduledOn.isEmpty()) {
            payload.put("scheduled_on", scheduledOn);
        }

        String maxMarksRaw = safe(etExamMaxMarks.getText() == null ? null : etExamMaxMarks.getText().toString(), "");
        if (!maxMarksRaw.isEmpty()) {
            try {
                payload.put("max_marks", Double.parseDouble(maxMarksRaw));
            } catch (NumberFormatException ignored) {
            }
        }

        String passingRaw = safe(etExamPassingMarks.getText() == null ? null : etExamPassingMarks.getText().toString(), "");
        if (!passingRaw.isEmpty()) {
            try {
                payload.put("passing_marks", Double.parseDouble(passingRaw));
            } catch (NumberFormatException ignored) {
            }
        }

        tvExamCreateStatus.setText("Creating exam...");

        ((App) getApplication()).getApiService().createExam(payload).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                btnCreateExam.setEnabled(true);
                if (!response.isSuccessful()) {
                    if (response.code() == 401) {
                        tvExamCreateStatus.setText("Session expired. Please login again.");
                    } else if (response.code() == 403) {
                        tvExamCreateStatus.setText("Create forbidden (HTTP 403). CSRF/permission issue.");
                    } else {
                        tvExamCreateStatus.setText("Create failed (HTTP " + response.code() + ")");
                    }
                    return;
                }

                tvExamCreateStatus.setText("Exam created successfully");
                etExamTitle.setText("");
                etExamScheduledOn.setText("");
                etExamMaxMarks.setText("");
                etExamPassingMarks.setText("");
                syncExamsFromServer();
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                btnCreateExam.setEnabled(true);
                tvExamCreateStatus.setText("Network error while creating exam");
            }
        });
    }

    private void resolveCourseId(String rawInput, CourseIdResolver resolver) {
        String input = safe(rawInput, "");
        if (input.isEmpty()) {
            resolver.onError("Course id/code is required");
            return;
        }

        try {
            long numeric = Long.parseLong(input);
            resolver.onResolved(numeric);
            return;
        } catch (NumberFormatException ignored) {
            // Not numeric; attempt lookup by course code.
        }

        ((App) getApplication()).getApiService().listCourses().enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    resolver.onError("Unable to validate course id/code (HTTP " + response.code() + ")");
                    return;
                }

                try {
                    String payload = response.body().string();
                    JSONArray items = new JSONArray(payload);
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.optJSONObject(i);
                        if (item == null) {
                            continue;
                        }
                        long id = item.optLong("id", -1L);
                        String code = safe(item.optString("code", ""), "");
                        if (id > 0 && input.equalsIgnoreCase(code)) {
                            resolver.onResolved(id);
                            return;
                        }
                    }
                    resolver.onError("Course code not found: " + input);
                } catch (Exception ex) {
                    resolver.onError("Unable to parse course list");
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                resolver.onError("Network error while validating course");
            }
        });
    }

    private interface CourseIdResolver {
        void onResolved(long courseId);
        void onError(String message);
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

    private String normalizeExamType(String raw) {
        String value = safe(raw, "marks").toLowerCase(Locale.getDefault());
        return ALLOWED_EXAM_TYPES.contains(value) ? value : "marks";
    }

    private String normalizeEvaluationMethod(String raw) {
        String value = safe(raw, "standard").toLowerCase(Locale.getDefault());
        return ALLOWED_EVALUATION_METHODS.contains(value) ? value : "standard";
    }

    private String normalizeScheduledOn(String raw) {
        String value = safe(raw, "");
        if (value.isEmpty()) {
            return "";
        }
        if (value.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return value + "T00:00:00Z";
        }
        if (value.matches("^\\d{4}-\\d{2}-\\d{2}T.+$")) {
            return value;
        }
        return "";
    }
}
