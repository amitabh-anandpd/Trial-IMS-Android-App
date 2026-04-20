package com.trialims;

import android.os.Bundle;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminDashboardActivity extends BaseActivity {

    private TextView tvDate;
    private RecyclerView rvUpcomingExams;
    private RecyclerView rvNews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        initViews();
        setupData();
        setupRecyclerViews();
    }

    private void initViews() {
        tvDate = findViewById(R.id.tv_date);
        rvUpcomingExams = findViewById(R.id.rv_upcoming_exams);
        rvNews = findViewById(R.id.rv_news);
    }

    private void setupData() {
        // Set current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));

        // Setup stat cards with actual data
        // In production, fetch from database or API
    }

    private void setupRecyclerViews() {
        // Setup upcoming exams RecyclerView
        rvUpcomingExams.setLayoutManager(new LinearLayoutManager(this));
        // rvUpcomingExams.setAdapter(new ExamAdapter(getUpcomingExams()));

        // Setup news RecyclerView
        rvNews.setLayoutManager(new LinearLayoutManager(this));
        // rvNews.setAdapter(new NewsAdapter(getRecentNews()));
    }

    // Sample data methods - replace with actual data fetching
    /*
    private List<Exam> getUpcomingExams() {
        List<Exam> exams = new ArrayList<>();
        exams.add(new Exam("Physics", "Quantum Mechanics", "Apr 25, 2026", 45, "published"));
        exams.add(new Exam("Mathematics", "Calculus II Final", "Apr 28, 2026", 52, "scheduled"));
        exams.add(new Exam("Chemistry", "Organic Chemistry", "May 2, 2026", 38, "draft"));
        return exams;
    }

    private List<NewsItem> getRecentNews() {
        List<NewsItem> news = new ArrayList<>();
        news.add(new NewsItem("Summer Break Dates Announced", "2h ago", "Announcement"));
        news.add(new NewsItem("New Lab Equipment Installed", "5h ago", "Facility"));
        news.add(new NewsItem("Parent-Teacher Meeting Schedule", "1d ago", "Event"));
        return news;
    }
    */
}
