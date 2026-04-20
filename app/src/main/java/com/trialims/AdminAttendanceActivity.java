package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.trialims.api.ApiClient;
import com.trialims.models.AttendanceRecord;
import com.trialims.models.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private TextView tvSubmitStatus;
    private EditText etCourseId;
    private EditText etDate;
    private EditText etRemarks;
    private Spinner spinnerStatus;

    private final List<String> studentRows = new ArrayList<>();
    private final List<User> loadedStudents = new ArrayList<>();
    private final Map<Long, String> pendingStatusByStudent = new HashMap<>();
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
        tvSubmitStatus = findViewById(R.id.tvAttendanceSubmitStatus);
        etCourseId = findViewById(R.id.etAttendanceCourseId);
        etDate = findViewById(R.id.etAttendanceDate);
        etRemarks = findViewById(R.id.etAttendanceRemarks);
        spinnerStatus = findViewById(R.id.spinnerAttendanceStatus);
        ListView studentsList = findViewById(R.id.listAdminAttendanceStudents);

        etDate.setText(LocalDate.now().toString());
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[] {"present", "absent", "late", "excused"}
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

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
        ImageView navAttendance = findViewById(R.id.navAttendance);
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

        btnAdminMarkAllPresent.setOnClickListener(v -> Toast.makeText(this,
            markAllPresent(),
            Toast.LENGTH_SHORT).show());

        btnAdminClearMarks.setOnClickListener(v -> {
            pendingStatusByStudent.clear();
            tvSubmitStatus.setText("Cleared pending attendance marks");
        });

        btnAdminLockSubmit.setOnClickListener(v -> submitAttendance());

        syncAttendanceStats();
    }

    private void syncAttendanceStats() {
        ((App) getApplication()).getApiService().listAttendanceRecords().enqueue(new Callback<List<AttendanceRecord>>() {
            @Override
            public void onResponse(Call<List<AttendanceRecord>> call, Response<List<AttendanceRecord>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    if (response.code() == 401) {
                        handleAuthExpired("Attendance");
                    } else if (response.code() == 403) {
                        tvSubmitStatus.setText("Attendance access forbidden (HTTP 403). Check permissions/CSRF.");
                    }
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
                    if (response.code() == 401) {
                        handleAuthExpired("Attendance");
                        return;
                    } else if (response.code() == 403) {
                        tvSubmitStatus.setText("Student list access forbidden (HTTP 403). Check permissions/CSRF.");
                    }
                    tvStudentsEmpty.setVisibility(View.VISIBLE);
                    return;
                }

                int totalStudents = 0;
                studentRows.clear();
                loadedStudents.clear();
                for (User user : response.body()) {
                    if (user.isStudent()) {
                        totalStudents++;
                        loadedStudents.add(user);
                        String username = safe(user.getUsername(), "Unknown");
                        String email = safe(user.getEmail(), "-");
                        studentRows.add(username + "\n" + email + "\nID: " + user.getId());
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

    private String markAllPresent() {
        if (loadedStudents.isEmpty()) {
            return "No students loaded yet";
        }
        pendingStatusByStudent.clear();
        for (User user : loadedStudents) {
            pendingStatusByStudent.put(user.getId(), "present");
        }
        tvSubmitStatus.setText("Marked " + loadedStudents.size() + " students as present (pending submit)");
        return "All students marked present";
    }

    private void submitAttendance() {
        String courseRaw = etCourseId.getText() == null ? "" : etCourseId.getText().toString().trim();
        String attendanceDate = etDate.getText() == null ? "" : etDate.getText().toString().trim();
        String defaultStatus = spinnerStatus.getSelectedItem() == null
                ? "present"
                : spinnerStatus.getSelectedItem().toString();
        String remarks = etRemarks.getText() == null ? "" : etRemarks.getText().toString().trim();

        if (courseRaw.isEmpty()) {
            tvSubmitStatus.setText("Course ID is required");
            return;
        }
        if (attendanceDate.isEmpty()) {
            tvSubmitStatus.setText("Attendance date is required");
            return;
        }
        if (loadedStudents.isEmpty()) {
            tvSubmitStatus.setText("No students loaded to submit attendance");
            return;
        }

        tvSubmitStatus.setText("Resolving course...");
        resolveCourseId(courseRaw, new CourseIdResolver() {
            @Override
            public void onResolved(long courseId) {
                tvSubmitStatus.setText("Submitting attendance...");
                ((App) getApplication()).getApiService().listAttendanceRecords().enqueue(new Callback<List<AttendanceRecord>>() {
                    @Override
                    public void onResponse(Call<List<AttendanceRecord>> call, Response<List<AttendanceRecord>> response) {
                        if (response.code() == 401) {
                            handleAuthExpired("Attendance submit");
                            return;
                        }

                        Map<Long, AttendanceRecord> existingByStudent = new HashMap<>();
                        if (response.isSuccessful() && response.body() != null) {
                            for (AttendanceRecord record : response.body()) {
                                if (record.getCourse() != courseId) {
                                    continue;
                                }
                                if (!attendanceDate.equals(safe(record.getAttendanceDate(), ""))) {
                                    continue;
                                }
                                if (record.getSubject() != null) {
                                    continue;
                                }
                                existingByStudent.put(record.getStudent(), record);
                            }
                        }

                        submitAttendanceRows(courseId, attendanceDate, defaultStatus, remarks, existingByStudent);
                    }

                    @Override
                    public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
                        submitAttendanceRows(courseId, attendanceDate, defaultStatus, remarks, new HashMap<>());
                    }
                });
            }

            @Override
            public void onError(String message) {
                tvSubmitStatus.setText(message);
            }
        });
    }

    private void submitAttendanceRows(long courseId,
                                      String attendanceDate,
                                      String defaultStatus,
                                      String remarks,
                                      Map<Long, AttendanceRecord> existingByStudent) {
        final int total = loadedStudents.size();
        final int[] completed = {0};
        final int[] created = {0};
        final int[] updated = {0};

        for (User student : loadedStudents) {
            String status = pendingStatusByStudent.containsKey(student.getId())
                    ? pendingStatusByStudent.get(student.getId())
                    : defaultStatus;

            AttendanceRecord existing = existingByStudent.get(student.getId());
            Call<okhttp3.ResponseBody> writeCall;

            if (existing != null) {
                Map<String, Object> patchPayload = new HashMap<>();
                patchPayload.put("status", status);
                patchPayload.put("report_type", "daily");
                patchPayload.put("remarks", remarks);
                writeCall = ((App) getApplication()).getApiService()
                        .patchAttendanceRecord((int) existing.getId(), patchPayload);
            } else {
                Map<String, Object> createPayload = new HashMap<>();
                createPayload.put("student", student.getId());
                createPayload.put("course", courseId);
                createPayload.put("attendance_date", attendanceDate);
                createPayload.put("status", status);
                createPayload.put("report_type", "daily");
                createPayload.put("remarks", remarks);
                writeCall = ((App) getApplication()).getApiService().createAttendanceRecord(createPayload);
            }

            AttendanceRecord finalExisting = existing;
            writeCall.enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    completed[0]++;
                    if (response.code() == 401) {
                        handleAuthExpired("Attendance submit");
                        return;
                    }
                    if (response.isSuccessful()) {
                        if (finalExisting == null) {
                            created[0]++;
                        } else {
                            updated[0]++;
                        }
                    }
                    if (completed[0] == total) {
                        int totalSuccess = created[0] + updated[0];
                        if (totalSuccess == 0) {
                            tvSubmitStatus.setText("No attendance changes applied. Check course id and date.");
                        } else {
                            tvSubmitStatus.setText("Attendance applied: created " + created[0] + ", updated " + updated[0] + " out of " + total);
                        }
                        syncAttendanceStats();
                    }
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    completed[0]++;
                    if (completed[0] == total) {
                        int totalSuccess = created[0] + updated[0];
                        if (totalSuccess == 0) {
                            tvSubmitStatus.setText("No attendance changes applied. Network or payload issue.");
                        } else {
                            tvSubmitStatus.setText("Attendance applied: created " + created[0] + ", updated " + updated[0] + " out of " + total);
                        }
                        syncAttendanceStats();
                    }
                }
            });
        }
    }

    private void handleAuthExpired(String source) {
        ((App) getApplication()).getSessionManager().clearSession();
        ApiClient.clearCookies();
        Toast.makeText(this, source + " session expired. Please login again.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void resolveCourseId(String rawInput, CourseIdResolver resolver) {
        String input = safe(rawInput, "");
        if (input.isEmpty()) {
            resolver.onError("Course ID/code is required");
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
                    resolver.onError("Unable to validate course ID/code (HTTP " + response.code() + ")");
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
}
