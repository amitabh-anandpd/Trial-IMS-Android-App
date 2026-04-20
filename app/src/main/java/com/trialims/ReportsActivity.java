package com.trialims;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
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
    private TextView emptyView;
    private EditText etReportTitle;
    private Spinner spinnerReportKind;
    private Button btnCreateReport;

    private final List<String> rows = new ArrayList<>();
    private ArrayAdapter<String> rowsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        enableEdgeToEdge(R.id.reportsRoot);

        progressView = findViewById(R.id.reportsProgress);
        emptyView = findViewById(R.id.tvReportsEmpty);
        etReportTitle = findViewById(R.id.etReportTitle);
        spinnerReportKind = findViewById(R.id.spinnerReportKind);
        btnCreateReport = findViewById(R.id.btnCreateReport);
        ListView listReports = findViewById(R.id.listReports);

        ArrayAdapter<String> kindAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[] {"exam", "attendance", "academic"}
        );
        kindAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportKind.setAdapter(kindAdapter);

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

        loadReports();
    }

    private void loadReports() {
        showLoading(true);
        ((App) getApplication()).getApiService().listRequestedReports().enqueue(new Callback<List<ReportRequestItem>>() {
            @Override
            public void onResponse(Call<List<ReportRequestItem>> call, Response<List<ReportRequestItem>> response) {
                showLoading(false);
                rows.clear();

                if (!response.isSuccessful() || response.body() == null) {
                    showEmpty("Unable to load reports (HTTP " + response.code() + ")");
                    rowsAdapter.notifyDataSetChanged();
                    return;
                }

                List<ReportRequestItem> data = response.body();
                for (ReportRequestItem item : data) {
                    rows.add(String.format(Locale.getDefault(),
                            "#%d  %s\nKind: %s\nCreated: %s",
                            item.getId(),
                            safe(item.getTitle(), "Untitled"),
                            safe(item.getReportKind(), "unknown"),
                            safe(item.getCreatedAt(), "-")
                    ));
                }

                rowsAdapter.notifyDataSetChanged();
                if (rows.isEmpty()) {
                    showEmpty("No report requests yet");
                } else {
                    emptyView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<ReportRequestItem>> call, Throwable t) {
                showLoading(false);
                showEmpty("Network error while loading reports");
                rowsAdapter.notifyDataSetChanged();
            }
        });
    }

    private void createReportRequest() {
        String title = etReportTitle.getText() == null ? "" : etReportTitle.getText().toString().trim();
        String kind = spinnerReportKind.getSelectedItem() == null ? "exam" : spinnerReportKind.getSelectedItem().toString();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter report title", Toast.LENGTH_SHORT).show();
            return;
        }

        btnCreateReport.setEnabled(false);
        btnCreateReport.setAlpha(0.7f);

        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        payload.put("report_kind", kind);
        payload.put("parameters", new HashMap<>());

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
}
