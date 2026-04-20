package com.trialims;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.trialims.models.ReportRequestItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportsActivity extends BaseActivity {

    private View progressView;
    private View skeletonView;
    private TextView emptyView;
    private EditText etReportTitle;
    private EditText etReportParameter;
    private Spinner spinnerReportKind;
    private Spinner spinnerReportMode;
    private Button btnCreateReport;
    private Button btnRetry;
    private Button btnPrev;
    private Button btnNext;
    private TextView tvPage;
    private TextView tvSummary;
    private ProgressBar progressExam;
    private ProgressBar progressAttendance;
    private ProgressBar progressAcademic;

    private final List<String> rows = new ArrayList<>();
    private final List<String> allRows = new ArrayList<>();
    private ArrayAdapter<String> rowsAdapter;

    private static final int PAGE_SIZE = 20;
    private int currentPage = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        enableEdgeToEdge(R.id.reportsRoot);

        progressView = findViewById(R.id.reportsProgress);
        skeletonView = findViewById(R.id.reportsSkeleton);
        emptyView = findViewById(R.id.tvReportsEmpty);
        etReportTitle = findViewById(R.id.etReportTitle);
        etReportParameter = findViewById(R.id.etReportParameter);
        spinnerReportKind = findViewById(R.id.spinnerReportKind);
        spinnerReportMode = findViewById(R.id.spinnerReportMode);
        btnCreateReport = findViewById(R.id.btnCreateReport);
        btnRetry = findViewById(R.id.btnReportsRetry);
        btnPrev = findViewById(R.id.btnReportsPrev);
        btnNext = findViewById(R.id.btnReportsNext);
        tvPage = findViewById(R.id.tvReportsPage);
        tvSummary = findViewById(R.id.tvReportsSummary);
        progressExam = findViewById(R.id.progressReportsExam);
        progressAttendance = findViewById(R.id.progressReportsAttendance);
        progressAcademic = findViewById(R.id.progressReportsAcademic);
        ListView listReports = findViewById(R.id.listReports);

        ArrayAdapter<String> kindAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[] {"exam", "attendance", "academic"}
        );
        kindAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportKind.setAdapter(kindAdapter);

        ArrayAdapter<String> modeAdapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            new String[] {"on_demand", "quick", "automated"}
        );
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportMode.setAdapter(modeAdapter);

        rowsAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rows) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                TextView text = row.findViewById(android.R.id.text1);
                text.setTextColor(ContextCompat.getColor(ReportsActivity.this, android.R.color.white));
                text.setTextSize(15f);
                return row;
            }
        };
        listReports.setAdapter(rowsAdapter);

        btnCreateReport.setOnClickListener(v -> createReportRequest());
        btnRetry.setOnClickListener(v -> loadReports());
        btnPrev.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                applyPagination();
            }
        });
        btnNext.setOnClickListener(v -> {
            int total = totalPages();
            if (currentPage < total) {
                currentPage++;
                applyPagination();
            }
        });

        loadReports();
    }

    private void loadReports() {
        showLoading(true);
        ((App) getApplication()).getApiService().listRequestedReports().enqueue(new Callback<List<ReportRequestItem>>() {
            @Override
            public void onResponse(Call<List<ReportRequestItem>> call, Response<List<ReportRequestItem>> response) {
                showLoading(false);
                allRows.clear();
                currentPage = 1;

                if (!response.isSuccessful() || response.body() == null) {
                    showEmpty("Unable to load reports (HTTP " + response.code() + ")");
                    rowsAdapter.notifyDataSetChanged();
                    btnRetry.setVisibility(View.VISIBLE);
                    return;
                }

                List<ReportRequestItem> data = response.body();
                int examCount = 0;
                int attendanceCount = 0;
                int academicCount = 0;
                for (ReportRequestItem item : data) {
                    String kind = safe(item.getReportKind(), "unknown").toLowerCase(Locale.getDefault());
                    if ("exam".equals(kind)) {
                        examCount++;
                    } else if ("attendance".equals(kind)) {
                        attendanceCount++;
                    } else if ("academic".equals(kind)) {
                        academicCount++;
                    }

                    allRows.add(String.format(Locale.getDefault(),
                            "#%d  %s\nKind: %s\nMode: %s\nCreated: %s",
                            item.getId(),
                            safe(item.getTitle(), "Untitled"),
                            safe(item.getReportKind(), "unknown"),
                            extractMode(item.getParameters()),
                            safe(item.getCreatedAt(), "-")
                    ));
                }

                bindSummary(data.size(), examCount, attendanceCount, academicCount);

                applyPagination();
                if (allRows.isEmpty()) {
                    showEmpty("No report requests yet");
                } else {
                    emptyView.setVisibility(View.GONE);
                    btnRetry.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<ReportRequestItem>> call, Throwable t) {
                showLoading(false);
                showEmpty("Network error while loading reports");
                rowsAdapter.notifyDataSetChanged();
                btnRetry.setVisibility(View.VISIBLE);
            }
        });
    }

    private void createReportRequest() {
        String title = etReportTitle.getText() == null ? "" : etReportTitle.getText().toString().trim();
        String kind = spinnerReportKind.getSelectedItem() == null ? "exam" : spinnerReportKind.getSelectedItem().toString();
        String mode = spinnerReportMode.getSelectedItem() == null ? "on_demand" : spinnerReportMode.getSelectedItem().toString();
        String parameter = etReportParameter.getText() == null ? "" : etReportParameter.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter report title", Toast.LENGTH_SHORT).show();
            return;
        }

        btnCreateReport.setEnabled(false);
        btnCreateReport.setAlpha(0.7f);

        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("report_kind", kind);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("request_mode", mode);
        if (!parameter.isEmpty()) {
            parameters.put("filter", parameter);
        }
        payload.put("parameters", parameters);

        ((App) getApplication()).getApiService().createRequestedReport(payload).enqueue(new Callback<ReportRequestItem>() {
            @Override
            public void onResponse(Call<ReportRequestItem> call, Response<ReportRequestItem> response) {
                btnCreateReport.setEnabled(true);
                btnCreateReport.setAlpha(1f);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ReportsActivity.this, "Failed to create report", Toast.LENGTH_SHORT).show();
                    return;
                }

                etReportTitle.setText("");
                etReportParameter.setText("");
                Toast.makeText(ReportsActivity.this, "Report request created", Toast.LENGTH_SHORT).show();
                loadReports();
            }

            @Override
            public void onFailure(Call<ReportRequestItem> call, Throwable t) {
                btnCreateReport.setEnabled(true);
                btnCreateReport.setAlpha(1f);
                Toast.makeText(ReportsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean loading) {
        progressView.setVisibility(loading ? View.VISIBLE : View.GONE);
        skeletonView.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            btnRetry.setVisibility(View.GONE);
        }
    }

    private void showEmpty(String message) {
        emptyView.setText(message);
        emptyView.setVisibility(View.VISIBLE);
    }

    private String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    private void applyPagination() {
        rows.clear();

        int start = Math.max(0, (currentPage - 1) * PAGE_SIZE);
        int end = Math.min(allRows.size(), start + PAGE_SIZE);
        if (start < end) {
            rows.addAll(allRows.subList(start, end));
        }

        rowsAdapter.notifyDataSetChanged();
        int total = totalPages();
        tvPage.setText("Page " + currentPage + "/" + total);
        btnPrev.setEnabled(currentPage > 1);
        btnNext.setEnabled(currentPage < total);
    }

    private int totalPages() {
        if (allRows.isEmpty()) {
            return 1;
        }
        return (int) Math.ceil(allRows.size() / (double) PAGE_SIZE);
    }

    private void bindSummary(int total, int exam, int attendance, int academic) {
        tvSummary.setText("Total: " + total + "  •  Exam: " + exam + "  •  Attendance: " + attendance + "  •  Academic: " + academic);
        if (total <= 0) {
            progressExam.setProgress(0);
            progressAttendance.setProgress(0);
            progressAcademic.setProgress(0);
            return;
        }

        progressExam.setProgress((int) Math.round((exam * 100.0) / total));
        progressAttendance.setProgress((int) Math.round((attendance * 100.0) / total));
        progressAcademic.setProgress((int) Math.round((academic * 100.0) / total));
    }

    private String extractMode(Object parameters) {
        if (!(parameters instanceof Map)) {
            return "on_demand";
        }
        Object value = ((Map<?, ?>) parameters).get("request_mode");
        return value == null ? "on_demand" : value.toString();
    }
}
