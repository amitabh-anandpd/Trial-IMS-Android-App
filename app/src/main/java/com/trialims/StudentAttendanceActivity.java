package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.EditText;

import com.trialims.models.AttendanceRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentAttendanceActivity extends BaseActivity {

    private TextView tvAttendanceOverall;
    private TextView tvAttendancePresent;
    private TextView tvAttendanceAbsent;
    private TextView tvAttendanceLate;
    private Spinner spinnerReportType;
    private EditText etMonth;
    private EditText etSubjectId;
    private TextView tvFilterStatus;
    private TextView tvRecordsEmpty;
    private SessionManager sessionManager;
    private final List<AttendanceRecord> myRecords = new ArrayList<>();
    private final List<String> filteredRows = new ArrayList<>();
    private ArrayAdapter<String> recordsAdapter;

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
        spinnerReportType = findViewById(R.id.spinnerAttendanceReportType);
        etMonth = findViewById(R.id.etAttendanceMonth);
        etSubjectId = findViewById(R.id.etAttendanceSubjectId);
        tvFilterStatus = findViewById(R.id.tvAttendanceFilterStatus);
        tvRecordsEmpty = findViewById(R.id.tvAttendanceRecordsEmpty);
        ListView listRecords = findViewById(R.id.listAttendanceRecords);
        Button btnApplyFilters = findViewById(R.id.btnApplyAttendanceFilters);

        ArrayAdapter<String> reportTypeAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[] {"daily", "monthly", "subject_wise"}
        );
        reportTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportType.setAdapter(reportTypeAdapter);

        recordsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, filteredRows);
        listRecords.setAdapter(recordsAdapter);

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
        btnApplyFilters.setOnClickListener(v -> applyFilters());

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
                myRecords.clear();

                for (AttendanceRecord record : response.body()) {
                    if (record.getStudent() != userId) {
                        continue;
                    }
                    myRecords.add(record);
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

                applyFilters();
            }

            @Override
            public void onFailure(Call<List<AttendanceRecord>> call, Throwable t) {
                tvFilterStatus.setText("Network error while loading attendance.");
            }
        });
    }

    private void applyFilters() {
        filteredRows.clear();
        String selectedType = spinnerReportType.getSelectedItem() == null
                ? "daily"
                : spinnerReportType.getSelectedItem().toString();
        String monthFilter = etMonth.getText() == null ? "" : etMonth.getText().toString().trim();
        String subjectRaw = etSubjectId.getText() == null ? "" : etSubjectId.getText().toString().trim();
        Long subjectFilter = null;

        if (!subjectRaw.isEmpty()) {
            try {
                subjectFilter = Long.parseLong(subjectRaw);
            } catch (NumberFormatException ignored) {
                tvFilterStatus.setText("Subject ID must be numeric.");
                recordsAdapter.notifyDataSetChanged();
                return;
            }
        }

        int matched = 0;
        for (AttendanceRecord record : myRecords) {
            String type = record.getReportType() == null ? "" : record.getReportType().trim().toLowerCase(Locale.getDefault());
            if (!selectedType.equals(type)) {
                continue;
            }

            String date = record.getAttendanceDate() == null ? "" : record.getAttendanceDate().trim();
            if (!monthFilter.isEmpty() && !date.startsWith(monthFilter)) {
                continue;
            }

            if (subjectFilter != null) {
                Long subjectId = record.getSubject();
                if (subjectId == null || !subjectFilter.equals(subjectId)) {
                    continue;
                }
            }

            matched++;
            filteredRows.add(
                    "Date: " + safe(date, "-")
                            + "\nStatus: " + safe(record.getStatus(), "-")
                            + "\nType: " + safe(record.getReportType(), "-")
                            + "\nSubject ID: " + (record.getSubject() == null ? "-" : record.getSubject())
                            + "\nRemarks: " + safe(record.getRemarks(), "-")
            );
        }

        tvRecordsEmpty.setVisibility(filteredRows.isEmpty() ? View.VISIBLE : View.GONE);
        tvFilterStatus.setText("Applied " + selectedType + " filters. Matched: " + matched);
        recordsAdapter.notifyDataSetChanged();
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
