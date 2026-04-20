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
                    if (response.code() == 401 || response.code() == 403) {
                        handleAuthExpired("Attendance");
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
                    if (response.code() == 401 || response.code() == 403) {
                        handleAuthExpired("Attendance");
                        return;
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

        long courseId;
        try {
            courseId = Long.parseLong(courseRaw);
        } catch (NumberFormatException ex) {
            tvSubmitStatus.setText("Course ID must be numeric");
            return;
        }

        tvSubmitStatus.setText("Submitting attendance...");
        final int total = loadedStudents.size();
        final int[] completed = {0};
        final int[] succeeded = {0};

        for (User student : loadedStudents) {
            String status = pendingStatusByStudent.containsKey(student.getId())
                    ? pendingStatusByStudent.get(student.getId())
                    : defaultStatus;

            Map<String, Object> payload = new HashMap<>();
            payload.put("student", student.getId());
            payload.put("course", courseId);
            payload.put("attendance_date", attendanceDate);
            payload.put("status", status);
            payload.put("report_type", "daily");
            payload.put("remarks", remarks);

            ((App) getApplication()).getApiService().createAttendanceRecord(payload)
                    .enqueue(new Callback<okhttp3.ResponseBody>() {
                        @Override
                        public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                            completed[0]++;
                            if (response.code() == 401 || response.code() == 403) {
                                handleAuthExpired("Attendance submit");
                                return;
                            }
                            if (response.isSuccessful()) {
                                succeeded[0]++;
                            }
                            if (completed[0] == total) {
                                if (succeeded[0] == 0) {
                                    tvSubmitStatus.setText("No attendance created. Check course id/date and student permissions.");
                                } else {
                                    tvSubmitStatus.setText("Submitted " + succeeded[0] + "/" + total + " attendance records");
                                }
                                syncAttendanceStats();
                            }
                        }

                        @Override
                        public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                            completed[0]++;
                            if (completed[0] == total) {
                                if (succeeded[0] == 0) {
                                    tvSubmitStatus.setText("No attendance created. Network or payload issue.");
                                } else {
                                    tvSubmitStatus.setText("Submitted " + succeeded[0] + "/" + total + " attendance records");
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
}
