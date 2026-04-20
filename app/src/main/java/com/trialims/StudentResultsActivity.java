package com.trialims;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.trialims.models.ExamItem;
import com.trialims.models.GradeItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentResultsActivity extends BaseActivity {

    private TextView tvResultsGpa;
    private TextView tvResultsDelta;
    private TextView tvResultsCourses;
    private TextView tvResultsGradesCount;
    private TextView tvResultsTopGrade;
    private TextView tvResultsCard1Title;
    private TextView tvResultsCard1Subtitle;
    private TextView tvResultsCard1Percent;
    private TextView tvResultsCard2Title;
    private TextView tvResultsCard2Subtitle;
    private TextView tvResultsCard2Percent;
    private ProgressBar progressResultsCard1;
    private ProgressBar progressResultsCard2;
    private View statusContainer;
    private TextView tvStatus;
    private Button btnRetry;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_results);
        enableEdgeToEdge(R.id.studentResultsRoot);

        sessionManager = ((App) getApplication()).getSessionManager();

        ImageView navHome = findViewById(R.id.navHome);
        ImageView navResults = findViewById(R.id.navResults);
        ImageView navAttendance = findViewById(R.id.navAttendance);
        ImageView navProfile = findViewById(R.id.navProfile);

        tvResultsGpa = findViewById(R.id.tvResultsGpa);
        tvResultsDelta = findViewById(R.id.tvResultsDelta);
        tvResultsCourses = findViewById(R.id.tvResultsCourses);
        tvResultsGradesCount = findViewById(R.id.tvResultsGradesCount);
        tvResultsTopGrade = findViewById(R.id.tvResultsTopGrade);
        tvResultsCard1Title = findViewById(R.id.tvResultsCard1Title);
        tvResultsCard1Subtitle = findViewById(R.id.tvResultsCard1Subtitle);
        tvResultsCard1Percent = findViewById(R.id.tvResultsCard1Percent);
        tvResultsCard2Title = findViewById(R.id.tvResultsCard2Title);
        tvResultsCard2Subtitle = findViewById(R.id.tvResultsCard2Subtitle);
        tvResultsCard2Percent = findViewById(R.id.tvResultsCard2Percent);
        progressResultsCard1 = findViewById(R.id.progressResultsCard1);
        progressResultsCard2 = findViewById(R.id.progressResultsCard2);
        statusContainer = findViewById(R.id.resultsStatusContainer);
        tvStatus = findViewById(R.id.tvResultsStatus);
        btnRetry = findViewById(R.id.btnResultsRetry);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentHomeActivity.class));
            finish();
        });

        navAttendance.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentAttendanceActivity.class));
            finish();
        });

        navResults.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentResultsActivity.class));
            finish();
        });

        navProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnRetry.setOnClickListener(v -> syncResultsFromServer());

        syncResultsFromServer();
    }

    private void syncResultsFromServer() {
        setStatus("Loading results...", false);

        long userId = sessionManager == null ? -1L : sessionManager.getUserId();
        if (userId <= 0) {
            setStatus("Session missing. Please login again.", true);
            return;
        }

        ((App) getApplication()).getApiService().listExams().enqueue(new Callback<List<ExamItem>>() {
            @Override
            public void onResponse(Call<List<ExamItem>> call, Response<List<ExamItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    setStatus("Unable to load exams data.", true);
                    return;
                }
                Map<Long, ExamItem> examMap = new HashMap<>();
                for (ExamItem exam : response.body()) {
                    examMap.put(exam.getId(), exam);
                }
                loadGradesAndBind(userId, examMap);
            }

            @Override
            public void onFailure(Call<List<ExamItem>> call, Throwable t) {
                setStatus("Network issue while loading exams.", true);
            }
        });
    }

    private void loadGradesAndBind(long userId, Map<Long, ExamItem> examMap) {
        ((App) getApplication()).getApiService().listGrades().enqueue(new Callback<List<GradeItem>>() {
            @Override
            public void onResponse(Call<List<GradeItem>> call, Response<List<GradeItem>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    setStatus("Unable to load grades data.", true);
                    return;
                }

                List<GradeItem> mine = new ArrayList<>();
                for (GradeItem grade : response.body()) {
                    if (grade.getStudent() == userId) {
                        mine.add(grade);
                    }
                }

                bindStats(mine, examMap);
                if (mine.isEmpty()) {
                    setStatus("No published grades yet.", false);
                } else {
                    hideStatus();
                }
            }

            @Override
            public void onFailure(Call<List<GradeItem>> call, Throwable t) {
                setStatus("Network issue while loading grades.", true);
            }
        });
    }

    private void bindStats(List<GradeItem> grades, Map<Long, ExamItem> examMap) {
        double gpaSum = 0;
        int gpaCount = 0;
        String topGrade = "-";
        double maxScore = -1;

        for (GradeItem grade : grades) {
            if (grade.getGradePoints() != null) {
                gpaSum += grade.getGradePoints();
                gpaCount++;
            }

            double score = scorePercent(grade);
            if (score > maxScore) {
                maxScore = score;
                String letter = safe(grade.getGradeLetter());
                topGrade = letter.isEmpty() ? String.format(Locale.getDefault(), "%.0f%%", score) : letter;
            }
        }

        if (gpaCount > 0) {
            double gpa = gpaSum / gpaCount;
            tvResultsGpa.setText(String.format(Locale.getDefault(), "%.2f", gpa));
            tvResultsDelta.setText(String.format(Locale.getDefault(), "Based on %d graded exams", grades.size()));
        } else {
            tvResultsGpa.setText("-");
            tvResultsDelta.setText("No grade points available yet");
        }

        tvResultsCourses.setText(String.valueOf(distinctExamCount(grades)));
        tvResultsGradesCount.setText(String.valueOf(grades.size()));
        tvResultsTopGrade.setText(topGrade);

        GradeItem latest = grades.size() > 0 ? grades.get(grades.size() - 1) : null;
        GradeItem previous = grades.size() > 1 ? grades.get(grades.size() - 2) : null;

        bindCard(latest, examMap, tvResultsCard1Title, tvResultsCard1Subtitle, tvResultsCard1Percent, progressResultsCard1);
        bindCard(previous, examMap, tvResultsCard2Title, tvResultsCard2Subtitle, tvResultsCard2Percent, progressResultsCard2);
    }

    private void bindCard(GradeItem grade, Map<Long, ExamItem> examMap, TextView title, TextView subtitle,
                          TextView percent, ProgressBar progressBar) {
        if (grade == null) {
            title.setText("No Data");
            subtitle.setText("Awaiting results");
            percent.setText("0%");
            progressBar.setProgress(0);
            return;
        }

        ExamItem exam = examMap.get(grade.getExam());
        String examTitle = exam == null ? "" : safe(exam.getTitle());
        title.setText(examTitle.isEmpty() ? "Exam #" + grade.getExam() : examTitle);

        String letter = safe(grade.getGradeLetter());
        if (!letter.isEmpty()) {
            subtitle.setText("Grade: " + letter);
        } else if (grade.getGradePoints() != null) {
            subtitle.setText(String.format(Locale.getDefault(), "GPA Points: %.2f", grade.getGradePoints()));
        } else {
            subtitle.setText("Marks available");
        }

        int score = (int) Math.round(scorePercent(grade));
        if (score < 0) {
            score = 0;
        }
        if (score > 100) {
            score = 100;
        }
        percent.setText(score + "%");
        progressBar.setProgress(score);
    }

    private double scorePercent(GradeItem grade) {
        if (grade.getMarksObtained() != null) {
            return grade.getMarksObtained();
        }
        if (grade.getGradePoints() != null) {
            return grade.getGradePoints() * 20.0;
        }
        return 0;
    }

    private int distinctExamCount(List<GradeItem> grades) {
        List<Long> ids = new ArrayList<>();
        for (GradeItem item : grades) {
            if (!ids.contains(item.getExam())) {
                ids.add(item.getExam());
            }
        }
        return ids.size();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private void setStatus(String message, boolean retryable) {
        statusContainer.setVisibility(View.VISIBLE);
        tvStatus.setText(message);
        btnRetry.setVisibility(retryable ? View.VISIBLE : View.GONE);
    }

    private void hideStatus() {
        statusContainer.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);
    }
}
